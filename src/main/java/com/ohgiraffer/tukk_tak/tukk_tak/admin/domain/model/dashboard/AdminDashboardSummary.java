package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard;

/*
 * comment.
 *  관리자 대시보드 요약 (조회 전용 값)
 *  카드마다 현재 전체 수와 "이번 달 늘어난 수"를 같이 가진다.
 * */

public record AdminDashboardSummary(
        long totalMembers,                  // 전체 사업자 회원 수 (탈퇴 제외)
        long newMembersThisMonth,           // 이번 달 가입한 사업자 회원 수 (탈퇴 제외)
        long totalSites,                    // 저장된 사이트 전체 (배포한 사이트도 포함)
        long newSitesThisMonth,             // 이번 달 새로 만든 사이트 수
        long publishedSites,                // 지금 배포 중인 사이트 수
        long newPublishedSitesThisMonth     // 이번 달에 배포된 사이트 수 (지금도 배포 중인 것만)
) {
}
