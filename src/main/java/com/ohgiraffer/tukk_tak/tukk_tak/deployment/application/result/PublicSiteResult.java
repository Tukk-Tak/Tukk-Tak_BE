package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  배포된 사이트 조회 결과 (발행본)
 * */

public record PublicSiteResult(
        String slug,                        // 링크명
        Map<String, Object> theme,          // 테마
        List<Map<String, Object>> rows,     // 화면 구성
        LocalDateTime publishedAt           // 발행한 시각
) {
}
