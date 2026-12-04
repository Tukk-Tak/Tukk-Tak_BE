package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.DeploymentStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "deployment")
public class DeploymentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_id", nullable = false)
    private Long siteId;

    @Column(nullable = false)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentStatus status;

    @Column(name = "deployed_at", nullable = false)
    private LocalDateTime deployedAt;

    @Column(name = "fail_reason", length = 500)
    private String failReason;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;


    // 도메인 → 엔티티
    public static DeploymentJpaEntity fromDomain(Deployment deployment) {
        DeploymentJpaEntity entity = new DeploymentJpaEntity();
        entity.id = deployment.getId();
        entity.siteId = deployment.getSiteId();
        entity.url = deployment.getUrl();
        entity.status = deployment.getStatus();
        entity.failReason = deployment.getFailReason();
        entity.deployedAt = deployment.getDeployedAt();
        entity.closedAt = deployment.getClosedAt();
        return entity;
    }

    // 엔티티 → 도메인
    public Deployment toDomain() {
        return Deployment.builder()
                .id(id)
                .siteId(siteId)
                .url(url)
                .status(status)
                .failReason(failReason)
                .deployedAt(deployedAt)
                .closedAt(closedAt)
                .build();
    }

}
