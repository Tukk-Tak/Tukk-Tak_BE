package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentHistoryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentSummaryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.payment.AdminPaymentUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request.AdminSearchRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.payment.AdminPaymentHistoryResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.payment.AdminPaymentSummaryResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  관리자 결제 API 컨트롤러 (/admin/payments)
 *  /admin/** 은 SecurityConfig에서 ADMIN 권한만 접근할 수 있게 막혀 있다.
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/payments")
public class AdminPaymentController {

    private final AdminPaymentUsecase adminPaymentUsecase;

    /*
     * comment.
     *  결제 매출 요약 조회 API
     *  누적 총 매출과 이번 달 매출을 보여준다. (결제 완료 건만 합산하고 취소된 결제는 뺀다)
     * */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AdminPaymentSummaryResponse>> getPaymentSummary() {
        AdminPaymentSummaryResult result = adminPaymentUsecase.getPaymentSummary();

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.PAYMENT_SUMMARY_FETCHED,
                AdminResponseMessage.PAYMENT_SUMMARY_FETCHED, AdminPaymentSummaryResponse.from(result)));
    }

    /*
     * comment.
     *  결제 내역 조회 API
     *  전체 회원의 결제 내역을 최신순으로 한 페이지씩 보여준다. (page는 0부터, size는 기본 10건)
     *  keyword로 회원 닉네임과 이름을 검색한다.
     * */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminPaymentHistoryResponse>> getPaymentHistory(
            @Valid AdminSearchRequest request) {
        AdminPaymentHistoryResult result = adminPaymentUsecase.getPaymentHistory(
                request.keyword(), request.page(), request.size());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.PAYMENT_HISTORY_FETCHED,
                AdminResponseMessage.PAYMENT_HISTORY_FETCHED, AdminPaymentHistoryResponse.from(result)));
    }

}
