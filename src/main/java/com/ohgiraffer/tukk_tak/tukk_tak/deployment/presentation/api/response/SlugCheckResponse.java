package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.SlugCheckResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;

/*
 * comment.
 *  링크명 확인 응답
 * */

public record SlugCheckResponse(
        String slug,                // 확인한 링크명
        boolean available,          // 쓸 수 있는지
        SlugCheckReason reason      // AVAILABLE, INVALID_FORMAT, RESERVED, TAKEN
) {
    public static SlugCheckResponse from(SlugCheckResult result) {
        return new SlugCheckResponse(result.slug(), result.available(), result.reason());
    }
}
