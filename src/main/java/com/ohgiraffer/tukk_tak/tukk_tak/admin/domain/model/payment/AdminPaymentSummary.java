package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment;

/*
 * comment.
 *  관리자 매출 요약 (결제 완료 건만 합산하고 취소된 결제는 뺀다)
 * */

public record AdminPaymentSummary(
        long totalRevenue,      // 누적 총 매출
        long monthlyRevenue     // 이번 달 매출
) {
}
