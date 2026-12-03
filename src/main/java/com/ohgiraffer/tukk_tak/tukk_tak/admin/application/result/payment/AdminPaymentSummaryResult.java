package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment;

import java.time.YearMonth;

/*
 * comment.
 *  관리자 매출 요약 결과
 * */

public record AdminPaymentSummaryResult(
        long totalRevenue,      // 누적 총 매출
        long monthlyRevenue,    // 이번 달 매출
        YearMonth baseMonth     // 이번 달 매출의 기준 월
) {
}
