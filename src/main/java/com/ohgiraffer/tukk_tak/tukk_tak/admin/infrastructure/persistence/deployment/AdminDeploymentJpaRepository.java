package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.DeploymentStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence.DeploymentJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/*
 * comment.
 *  관리자 배포 조회용 Spring Data JPA 인터페이스 (배포, 사이트, 회원을 한 번에 조인)
 *  제작자는 사이트 주인(site.member_id)이다. 상태(SUCCESS/FAILED)만 바꿔서 공개 목록과 오류 목록에 같이 쓴다.
 * */

public interface AdminDeploymentJpaRepository extends JpaRepository<DeploymentJpaEntity, Long> {

    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeployment("
            + "d.id, m.id, m.nickname, m.name, d.url, d.failReason, d.deployedAt) "
            + "from DeploymentJpaEntity d, SiteJpaEntity s, MemberJpaEntity m "
            + "where d.siteId = s.id and s.memberId = m.id and d.status = :status "
            + "order by d.deployedAt desc, d.id desc",
            countQuery = "select count(d) from DeploymentJpaEntity d, SiteJpaEntity s, MemberJpaEntity m "
                    + "where d.siteId = s.id and s.memberId = m.id and d.status = :status")
    Page<AdminDeployment> findPage(@Param("status") DeploymentStatus status, Pageable pageable);

    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeployment("
            + "d.id, m.id, m.nickname, m.name, d.url, d.failReason, d.deployedAt) "
            + "from DeploymentJpaEntity d, SiteJpaEntity s, MemberJpaEntity m "
            + "where d.siteId = s.id and s.memberId = m.id and d.status = :status "
            + "and (m.nickname like :pattern escape '!' or m.name like :pattern escape '!' "
            + "or d.url like :pattern escape '!') "
            + "order by d.deployedAt desc, d.id desc",
            countQuery = "select count(d) from DeploymentJpaEntity d, SiteJpaEntity s, MemberJpaEntity m "
                    + "where d.siteId = s.id and s.memberId = m.id and d.status = :status "
                    + "and (m.nickname like :pattern escape '!' or m.name like :pattern escape '!' "
                    + "or d.url like :pattern escape '!')")
    Page<AdminDeployment> searchPage(@Param("status") DeploymentStatus status,
                                     @Param("pattern") String pattern, Pageable pageable);


}
