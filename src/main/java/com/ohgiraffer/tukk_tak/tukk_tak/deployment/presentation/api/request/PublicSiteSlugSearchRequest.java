package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/*
 * comment.
 *  공개 사이트 링크명 목록 조회 요청 (쿼리 파라미터)
 *  page는 0부터, size는 최대 5000이고, 생략하면 0페이지에 1000개다.
 * */

public record PublicSiteSlugSearchRequest(
        @Min(value = 0, message = "page는 0 이상이어야 합니다.")
        Integer page,       // 페이지 번호 (0부터)
        @Min(value = 1, message = "size는 1 이상이어야 합니다.")
        @Max(value = 5000, message = "size는 5000 이하여야 합니다.")
        Integer size        // 페이지 크기
) {
    public PublicSiteSlugSearchRequest {
        page = page == null ? 0 : page;
        size = size == null ? 1000 : size;
    }

    // 조회 시작 위치(page × size)가 int 범위를 넘으면 JPA 단계에서 500이 나므로 미리 400으로 막는다
    @AssertTrue(message = "page와 size의 조합이 너무 큽니다.")
    public boolean isOffsetInRange() {
        return (long) page * size <= Integer.MAX_VALUE;
    }
}
