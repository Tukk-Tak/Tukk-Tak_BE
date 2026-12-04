package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment.AdminDeploymentListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.support.GrafanaUrlResolver;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.deployment.AdminDeploymentUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeploymentPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.deployment.AdminDeploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * comment.
 *  관리자 배포 조회 서비스
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDeploymentService implements AdminDeploymentUsecase {

    private final AdminDeploymentRepository adminDeploymentRepository;
    private final GrafanaUrlResolver grafanaUrlResolver;

    @Override
    public AdminDeploymentListResult getDeployments(String keyword, int page, int size) {
        return toResult(adminDeploymentRepository.findPublishedPage(keyword, page, size), page, size);
    }

    @Override
    public AdminDeploymentListResult getDeploymentErrors(String keyword, int page, int size) {
        return toResult(adminDeploymentRepository.findFailedPage(keyword, page, size), page, size);
    }

    private AdminDeploymentListResult toResult(AdminDeploymentPage deploymentPage, int page, int size) {
        // 1. 한 줄마다 그라파나 주소를 붙인다
        var items = deploymentPage.content().stream()
                .map(d -> new AdminDeploymentListResult.Item(d, grafanaUrlResolver.resolve(d.url())))
                .toList();

        // 2. 전체 페이지 수를 계산한다 (나머지가 있으면 한 페이지 더)
        int totalPages = (int) ((deploymentPage.totalElements() + size - 1) / size);

        return new AdminDeploymentListResult(items, page, size, deploymentPage.totalElements(), totalPages);
    }

}
