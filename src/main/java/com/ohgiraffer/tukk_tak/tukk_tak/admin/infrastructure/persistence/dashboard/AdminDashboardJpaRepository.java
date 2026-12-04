package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.Role;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 대시보드용 Spring Data JPA 인터페이스 (회원과 사이트를 개수로만 읽는다)
 * */

public interface AdminDashboardJpaRepository extends JpaRepository<MemberJpaEntity, Long> {

    // 해당 권한과 상태의 회원 수
    @Query("select count(m) from MemberJpaEntity m where m.role = :role and m.status = :status")
    long countMembers(@Param("role") Role role, @Param("status") MemberStatus status);

    // 해당 권한과 상태의 회원 중 지정한 시각 이후에 가입한 수
    @Query("select count(m) from MemberJpaEntity m "
            + "where m.role = :role and m.status = :status and m.createdAt >= :from")
    long countMembersSince(@Param("role") Role role, @Param("status") MemberStatus status,
                           @Param("from") Instant from);

    // 저장된 사이트 전체 수 (초안과 배포 모두)
    @Query("select count(s) from SiteJpaEntity s")
    long countSites();

    // 지정한 시각 이후에 만든 사이트 수
    @Query("select count(s) from SiteJpaEntity s where s.createdAt >= :from")
    long countSitesCreatedSince(@Param("from") LocalDateTime from);

    // 해당 상태의 사이트 수
    @Query("select count(s) from SiteJpaEntity s where s.status = :status")
    long countSitesByStatus(@Param("status") SiteStatus status);

    // 해당 상태의 사이트 중 지정한 시각 이후에 배포된 수
    @Query("select count(s) from SiteJpaEntity s where s.status = :status and s.publishedAt >= :from")
    long countSitesPublishedSince(@Param("status") SiteStatus status, @Param("from") LocalDateTime from);


}
