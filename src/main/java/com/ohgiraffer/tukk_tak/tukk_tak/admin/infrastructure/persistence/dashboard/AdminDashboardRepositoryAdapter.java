package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminDashboardSummary;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard.AdminDashboardRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.Role;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDateTime;

/*
 * comment.
 *  AdminDashboardRepository 포트의 구현체
 *  회원은 사업자 회원(BUSINESS) 중 탈퇴하지 않은(ACTIVE) 회원만 센다. (회원 목록과 같은 기준)
 * */

@Repository
@RequiredArgsConstructor
public class AdminDashboardRepositoryAdapter implements AdminDashboardRepository {

    private final AdminDashboardJpaRepository jpaRepository;

    @Override
    public AdminDashboardSummary summarize(Instant monthStartAt, LocalDateTime monthStartTime) {
        long totalMembers = jpaRepository.countMembers(Role.BUSINESS, MemberStatus.ACTIVE);
        long newMembers = jpaRepository.countMembersSince(Role.BUSINESS, MemberStatus.ACTIVE, monthStartAt);
        long totalSites = jpaRepository.countSites();
        long newSites = jpaRepository.countSitesCreatedSince(monthStartTime);
        long publishedSites = jpaRepository.countSitesByStatus(SiteStatus.PUBLISHED);
        long newPublishedSites = jpaRepository.countSitesPublishedSince(SiteStatus.PUBLISHED, monthStartTime);

        return new AdminDashboardSummary(totalMembers, newMembers, totalSites, newSites,
                publishedSites, newPublishedSites);
    }

}
