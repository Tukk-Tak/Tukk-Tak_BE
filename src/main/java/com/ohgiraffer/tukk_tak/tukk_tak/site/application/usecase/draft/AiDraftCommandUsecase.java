package com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.command.CreateAiDraftCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;

public interface AiDraftCommandUsecase {

    // AI 초안 생성
    // PENDING 상태로 저장하고 바로 돌려줌 - 실제 생성은 백그라운드에서
    CreateAiDraftResult createAiDraft(CreateAiDraftCommand command);

    record CreateAiDraftResult(
            Long draftId,
            AiDraftStatus status
    ) {}
}
