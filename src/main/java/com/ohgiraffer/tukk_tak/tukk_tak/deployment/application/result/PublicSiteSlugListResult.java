package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result;

import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  공개된 사이트 링크명 목록 조회 결과 (검색 노출용 사이트맵)
 *  링크명과 마지막 수정 시각만 담는다.
 * */

public record PublicSiteSlugListResult(
        List<Item> content,     // 링크명 목록
        int page,               // 현재 페이지 (0부터)
        int size,               // 페이지 크기
        long totalElements,     // 전체 개수
        int totalPages          // 전체 페이지 수
) {
    /*
     * comment.
     *  링크명 한 건
     * */

    public record Item(
            String slug,                    // 링크명
            LocalDateTime lastModified      // 배포한 시각 (공개 화면이 마지막으로 바뀐 시점)
    ) {
    }
}
