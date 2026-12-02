package com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;

import java.util.List;
import java.util.Map;

public interface AiDraftQueryUsecase {

    GetAiDraftResult getAiDraft(Long draftId, Long memberId);

    record GetAiDraftResult(
            Long draftId,
            AiDraftStatus status,
            Map<String, Object> theme,
            List<Map<String, Object>> rows,
            String failReason
    ) {}
}
