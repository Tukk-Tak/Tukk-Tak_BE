package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;

/*
 * comment.
 *  링크명 확인 결과
 * */

public record SlugCheckResult(
        String slug,                // 확인한 링크명
        boolean available,          // 쓸 수 있는지
        SlugCheckReason reason      // 이유 (쓸 수 있으면 AVAILABLE)
) {
}
