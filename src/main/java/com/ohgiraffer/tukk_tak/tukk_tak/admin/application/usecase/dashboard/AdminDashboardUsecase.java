package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminDashboardSummaryResult;

/*
 * comment.
 *  관리자 대시보드 조회 입구 (요약)
 * */

public interface AdminDashboardUsecase {

    // 회원과 사이트 요약(전체 수와 이번 달 증가분)을 조회한다
    AdminDashboardSummaryResult getSummary();

}
