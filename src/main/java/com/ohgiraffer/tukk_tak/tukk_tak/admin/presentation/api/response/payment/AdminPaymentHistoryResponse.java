package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentHistoryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentMethod;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;

import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  관리자 결제 내역 응답 (한 페이지)
 * */

public record AdminPaymentHistoryResponse(
        List<AdminPaymentItem> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 결제 건수
        int totalPages          // 전체 페이지 수
) {
    public static AdminPaymentHistoryResponse from(AdminPaymentHistoryResult result) {
        return new AdminPaymentHistoryResponse(
                result.content().stream().map(AdminPaymentItem::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    // 결제 내역 한 줄
    public record AdminPaymentItem(
            String orderId,
            Long memberId,
            String nickname,
            PlanName planName,
            int amount,
            PaymentMethod method,
            PaymentStatus status,       // PAID: 결제 완료, CANCELED: 취소됨
            LocalDateTime paidAt
    ) {

        public static AdminPaymentItem from(AdminPaymentHistory history) {
            return new AdminPaymentItem(history.orderId(), history.memberId(), history.nickname(),
                    history.planName(), history.amount(), history.method(), history.status(),
                    history.paidAt());
        }

    }
}
