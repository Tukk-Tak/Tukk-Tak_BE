package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeployment;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeploymentPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.deployment.AdminDeploymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.common.LikePattern;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.DeploymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

/*
 * comment.
 *  AdminDeploymentRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class AdminDeploymentRepositoryAdapter implements AdminDeploymentRepository {

    private final AdminDeploymentJpaRepository jpaRepository;

    @Override
    public AdminDeploymentPage findPublishedPage(String keyword, int page, int size) {
        return find(DeploymentStatus.SUCCESS, keyword, page, size);
    }

    @Override
    public AdminDeploymentPage findFailedPage(String keyword, int page, int size) {
        return find(DeploymentStatus.FAILED, keyword, page, size);
    }

    private AdminDeploymentPage find(DeploymentStatus status, String keyword, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<AdminDeployment> result = (keyword == null)
                ? jpaRepository.findPage(status, pageable)
                : jpaRepository.searchPage(status, LikePattern.contains(keyword), pageable);
        return new AdminDeploymentPage(result.getContent(), result.getTotalElements());
    }

}
