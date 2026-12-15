package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteSlugListResult;

import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  공개된 사이트 링크명 목록 조회 응답 (검색 노출용 사이트맵)
 * */

public record PublicSiteSlugListResponse(
        List<Item> content,     // 링크명 목록
        int page,               // 현재 페이지 (0부터)
        int size,               // 페이지 크기
        long totalElements,     // 전체 개수
        int totalPages          // 전체 페이지 수
) {
    public static PublicSiteSlugListResponse from(PublicSiteSlugListResult result) {
        List<Item> content = result.content().stream()
                .map(item -> new Item(item.slug(), item.lastModified()))
                .toList();
        return new PublicSiteSlugListResponse(content, result.page(), result.size(),
                result.totalElements(), result.totalPages());
    }

    /*
     * comment.
     *  링크명 한 건
     * */

    public record Item(
            String slug,                    // 링크명
            LocalDateTime lastModified      // 배포한 시각
    ) {
    }
}
