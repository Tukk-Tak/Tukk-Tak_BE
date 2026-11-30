package com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.response;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftCommandUsecase.CreateAiDraftResult;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;

public record CreateAiDraftResponse(
        String draftId,
        AiDraftStatus status
) {
    public static CreateAiDraftResponse from(CreateAiDraftResult result) {
        return new CreateAiDraftResponse(result.draftId(), result.status());
    }
}
