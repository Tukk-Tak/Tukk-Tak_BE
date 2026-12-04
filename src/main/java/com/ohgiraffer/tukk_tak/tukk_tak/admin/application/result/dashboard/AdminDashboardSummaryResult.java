package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard;

import java.time.LocalDate;

/*
 * comment.
 *  관리자 대시보드 요약 결과
 * */

public record AdminDashboardSummaryResult(
        long totalMembers,                  // 전체 사업자 회원 수
        long newMembersThisMonth,           // 이번 달 가입자 수
        long totalSites,                    // 저장된 사이트 전체
        long newSitesThisMonth,             // 이번 달 새로 만든 사이트 수
        long publishedSites,                // 배포 중인 사이트 수
        long newPublishedSitesThisMonth,    // 이번 달 배포된 사이트 수
        LocalDate baseDate                  // 화면의 "○○ 기준" 날짜 (오늘)
) {
}
