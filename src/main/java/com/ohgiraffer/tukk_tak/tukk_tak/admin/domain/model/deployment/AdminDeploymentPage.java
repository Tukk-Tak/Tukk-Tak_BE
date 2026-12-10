package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment;

import java.util.List;

/*
 * comment.
 *  관리자 배포 목록 한 페이지 (도메인이 Spring Data의 Page를 알지 않도록 직접 만든 값)
 * */

public record AdminDeploymentPage(
        List<AdminDeployment> content,
        long totalElements
) {
}
