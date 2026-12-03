package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminDashboardSummaryResult;

/*
 * comment.
 *  관리자 대시보드 요약 응답
 * */

public record AdminDashboardSummaryResponse(
        long totalMembers,                  // 총 가입자 수 (탈퇴 제외)
        long newMembersThisMonth,           // 총 가입자 수 카드의 "이번 달 +N명"
        long totalSites,                    // 저장된 초안 수 (저장된 사이트 전체)
        long newSitesThisMonth,             // 저장된 초안 수 카드의 "이번 달 +N개"
        long publishedSites,                // 배포 사이트 수
        long newPublishedSitesThisMonth,    // 배포 사이트 수 카드의 "이번 달 +N개"
        String baseDate                     // 화면의 "○○ 기준" 날짜 (예: 2026-12-03)
) {
    public static AdminDashboardSummaryResponse from(AdminDashboardSummaryResult result) {
        return new AdminDashboardSummaryResponse(result.totalMembers(), result.newMembersThisMonth(),
                result.totalSites(), result.newSitesThisMonth(), result.publishedSites(),
                result.newPublishedSitesThisMonth(), result.baseDate().toString());
    }
}
