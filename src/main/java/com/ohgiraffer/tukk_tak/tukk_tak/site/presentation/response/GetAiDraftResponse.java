package com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.response;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftQueryUsecase.GetAiDraftResult;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;

import java.util.List;
import java.util.Map;

public record GetAiDraftResponse(
        Long draftId,
        AiDraftStatus status,
        Map<String, Object> theme,
        List<Map<String, Object>> rows,
        String failReason
) {
    public static GetAiDraftResponse from(GetAiDraftResult result) {
        return new GetAiDraftResponse(
                result.draftId(), result.status(), result.theme(), result.rows(), result.failReason());
    }
}
