package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftForbiddenException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiDraftQueryService implements AiDraftQueryUsecase {

    private final AiDraftRepository aiDraftRepository;

    @Override
    public GetAiDraftResult getAiDraft(Long draftId, Long memberId) {
        AiDraft draft = aiDraftRepository.findById(draftId)
                .orElseThrow(() -> new AiDraftNotFoundException("AI 초안을 찾을 수 없어요."));

        if (!draft.isOwnedBy(memberId)) {
            throw new AiDraftForbiddenException("본인의 AI 초안만 볼 수 있어요.");
        }

        return new GetAiDraftResult(
                draft.getId(), draft.getStatus(), draft.getTheme(), draft.getRows(), draft.getFailReason());
    }
}