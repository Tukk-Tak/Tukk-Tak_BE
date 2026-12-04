package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminDashboardSummaryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard.AdminDashboardUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminDashboardSummary;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard.AdminDashboardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/*
 * comment.
 *  관리자 대시보드 조회 서비스
 *  이번 달은 한국 시간 기준 달의 1일 0시부터다.
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardService implements AdminDashboardUsecase {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final AdminDashboardRepository adminDashboardRepository;

    @Override
    public AdminDashboardSummaryResult getSummary() {
        // 1. 오늘과 이번 달 1일을 구한다
        LocalDate today = LocalDate.now(SEOUL);
        LocalDate monthStart = today.withDayOfMonth(1);

        // 2. 이번 달 시작 시각을 두 가지 형태로 만든다 (회원은 Instant, 사이트는 LocalDateTime으로 저장돼 있다)
        Instant monthStartAt = monthStart.atStartOfDay(SEOUL).toInstant();
        LocalDateTime monthStartTime = monthStart.atStartOfDay();

        // 3. 회원과 사이트 수를 합산한다
        AdminDashboardSummary summary = adminDashboardRepository.summarize(monthStartAt, monthStartTime);

        return new AdminDashboardSummaryResult(summary.totalMembers(), summary.newMembersThisMonth(),
                summary.totalSites(), summary.newSitesThisMonth(), summary.publishedSites(),
                summary.newPublishedSitesThisMonth(), today);
    }

}
