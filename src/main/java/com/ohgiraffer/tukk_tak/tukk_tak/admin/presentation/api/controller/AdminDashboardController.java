package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminDashboardSummaryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard.AdminDashboardUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.dashboard.AdminDashboardSummaryResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  관리자 대시보드 API 컨트롤러 (/admin/dashboard)
 *  /admin/** 은 SecurityConfig에서 ADMIN 권한만 접근할 수 있게 막혀 있다.
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardUsecase adminDashboardUsecase;

    /*
     * comment.
     *  대시보드 요약 조회 API
     *  총 가입자 수, 저장된 초안 수, 배포 사이트 수 카드와 각 카드의 이번 달 증가분을 한 번에 보여준다.
     *  AI 사용 횟수 그래프는 따로 조회한다.
     * */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AdminDashboardSummaryResponse>> getSummary() {
        AdminDashboardSummaryResult result = adminDashboardUsecase.getSummary();

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.DASHBOARD_SUMMARY_FETCHED,
                AdminResponseMessage.DASHBOARD_SUMMARY_FETCHED, AdminDashboardSummaryResponse.from(result)));
    }

}
