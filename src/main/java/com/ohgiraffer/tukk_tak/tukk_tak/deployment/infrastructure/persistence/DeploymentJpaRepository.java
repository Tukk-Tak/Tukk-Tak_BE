package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.DeploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DeploymentJpaRepository extends JpaRepository<DeploymentJpaEntity, Long> {

    List<DeploymentJpaEntity> findBySiteIdInOrderByDeployedAtDescIdDesc(List<Long> siteIds);

    // 사이트에서 from 상태인 배포를 to 상태로 바꾸고 닫은 시각을 적는다 (공개 중인 배포 닫기용)
    @Modifying(flushAutomatically = true)
    @Query("update DeploymentJpaEntity d set d.status = :to, d.closedAt = :closedAt "
            + "where d.siteId = :siteId and d.status = :from")
    int updateStatusBySiteId(@Param("siteId") Long siteId,
                             @Param("from") DeploymentStatus from,
                             @Param("to") DeploymentStatus to,
                             @Param("closedAt") LocalDateTime closedAt);

}
