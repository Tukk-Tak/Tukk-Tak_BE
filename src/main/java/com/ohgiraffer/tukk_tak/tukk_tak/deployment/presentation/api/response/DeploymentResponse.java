package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.DeploymentResult;

import java.time.LocalDateTime;

/*
 * comment.
 *  배포 응답
 * */

public record DeploymentResponse(
        Long siteId,                // 배포한 사이트
        String slug,                // 링크명
        String url,                 // 공개 주소
        LocalDateTime deployedAt    // 배포한 시각
) {
    public static DeploymentResponse from(DeploymentResult result) {
        return new DeploymentResponse(result.siteId(), result.slug(), result.url(), result.deployedAt());
    }
}
