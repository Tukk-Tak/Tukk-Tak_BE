package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request;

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
}
