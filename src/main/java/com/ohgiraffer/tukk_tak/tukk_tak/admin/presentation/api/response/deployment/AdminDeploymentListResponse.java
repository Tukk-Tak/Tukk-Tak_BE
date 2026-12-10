package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment.AdminDeploymentListResult;

import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  관리자 배포 사이트 목록 응답 (한 페이지)
 * */

public record AdminDeploymentListResponse(
        List<AdminDeploymentItem> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 배포 사이트 수
        int totalPages          // 전체 페이지 수
) {
    public static AdminDeploymentListResponse from(AdminDeploymentListResult result) {
        return new AdminDeploymentListResponse(
                result.content().stream().map(AdminDeploymentItem::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    // 배포 사이트 한 줄
    public record AdminDeploymentItem(
            Long deploymentId,
            Long memberId,
            String nickname,        // 제작자 닉네임(사업장명)
            String name,            // 제작자 이름
            String url,             // 배포된 사이트 주소
            String grafanaUrl,      // 그라파나 주소 (설정이 없으면 null)
            LocalDateTime deployedAt    // 배포 일시 (한국 시간)
    ) {
        public static AdminDeploymentItem from(AdminDeploymentListResult.Item item) {
            var d = item.deployment();
            return new AdminDeploymentItem(d.deploymentId(), d.memberId(), d.nickname(), d.name(),
                    d.url(), item.grafanaUrl(), d.deployedAt());
        }
    }
}
