package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.DeploymentStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.DeploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/*
 * comment.
 *  AdminDeploymentRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class DeploymentRepositoryAdapter implements DeploymentRepository {

    private final DeploymentJpaRepository jpaRepository;

    @Override
    public Deployment save(Deployment deployment) {
        return jpaRepository.save(DeploymentJpaEntity.fromDomain(deployment)).toDomain();
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    // UPDATE는 트랜잭션이 필요해서, 호출하는 쪽에 트랜잭션이 없어도 동작하게 붙여 둔다
    @Override
    @Transactional
    public int closeAllActiveBySiteId(Long siteId, LocalDateTime closedAt) {
        return jpaRepository.updateStatusBySiteId(siteId, DeploymentStatus.SUCCESS, DeploymentStatus.CLOSED,
                closedAt);
    }

}
