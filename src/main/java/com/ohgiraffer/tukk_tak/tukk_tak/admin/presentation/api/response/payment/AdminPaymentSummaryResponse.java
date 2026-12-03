package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentSummaryResult;

/*
 * comment.
 *  관리자 매출 요약 응답
 * */

public record AdminPaymentSummaryResponse(
        long totalRevenue,      // 누적 총 매출
        long monthlyRevenue,    // 이번 달 매출
        String baseMonth        // 이번 달 매출의 기준 월 (예: 2026-12)
) {
    public static AdminPaymentSummaryResponse from(AdminPaymentSummaryResult result) {
        return new AdminPaymentSummaryResponse(result.totalRevenue(), result.monthlyRevenue(),
                result.baseMonth().toString());
    }
}
