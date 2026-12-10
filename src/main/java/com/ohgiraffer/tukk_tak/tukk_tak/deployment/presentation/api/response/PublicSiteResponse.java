package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  배포된 사이트 조회 응답 (theme, rows는 사이트 조회 GET /site/{siteId}와 같은 형식)
 * */

public record PublicSiteResponse(
        String slug,                        // 링크명
        Map<String, Object> theme,          // 테마
        List<Map<String, Object>> rows,     // 화면 구성
        LocalDateTime publishedAt           // 발행한 시각
) {
    public static PublicSiteResponse from(PublicSiteResult result) {
        return new PublicSiteResponse(result.slug(), result.theme(), result.rows(), result.publishedAt());
    }
}
