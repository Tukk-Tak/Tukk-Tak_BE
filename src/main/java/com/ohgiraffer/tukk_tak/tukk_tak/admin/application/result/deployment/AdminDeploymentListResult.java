package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeployment;

import java.util.List;

/*
 * comment.
 *  관리자 배포 목록 조회 결과 (한 페이지, 공개 목록과 오류 목록이 같이 쓴다)
 * */

public record AdminDeploymentListResult(
        List<Item> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 건수
        int totalPages          // 전체 페이지 수
) {
    // 배포 한 줄과 그 그라파나 주소
    public record Item(AdminDeployment deployment, String grafanaUrl) {
    }
}
