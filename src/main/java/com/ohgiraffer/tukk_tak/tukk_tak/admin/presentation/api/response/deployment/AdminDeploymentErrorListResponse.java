package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment.AdminDeploymentListResult;

import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  관리자 배포 오류 목록 응답 (한 페이지)
 * */

public record AdminDeploymentErrorListResponse(
        List<AdminDeploymentErrorItem> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 오류 건수
        int totalPages          // 전체 페이지 수
) {
    public static AdminDeploymentErrorListResponse from(AdminDeploymentListResult result) {
        return new AdminDeploymentErrorListResponse(
                result.content().stream().map(AdminDeploymentErrorItem::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    // 배포 오류 한 줄
    public record AdminDeploymentErrorItem(
            Long deploymentId,
            Long memberId,
            String nickname,        // 제작자 닉네임(사업장명)
            String name,            // 제작자 이름
            String url,             // 배포하려던 주소
            String grafanaUrl,      // 그라파나 주소 (설정이 없으면 null)
            String failReason,      // 오류 사유
            LocalDateTime failedAt  // 오류 일시 (한국 시간)
    ) {
        public static AdminDeploymentErrorItem from(AdminDeploymentListResult.Item item) {
            var d = item.deployment();
            return new AdminDeploymentErrorItem(d.deploymentId(), d.memberId(), d.nickname(), d.name(),
                    d.url(), item.grafanaUrl(), d.failReason(), d.deployedAt());
        }
    }
}
