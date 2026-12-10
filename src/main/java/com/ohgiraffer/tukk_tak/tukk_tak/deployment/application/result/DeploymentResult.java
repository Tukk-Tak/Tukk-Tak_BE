package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result;

import java.time.LocalDateTime;

/*
 * comment.
 *  배포 결과
 * */

public record DeploymentResult(
        Long siteId,                // 배포한 사이트
        String slug,                // 링크명
        String url,                 // 공개 주소
        LocalDateTime deployedAt    // 배포한 시각
) {
}
