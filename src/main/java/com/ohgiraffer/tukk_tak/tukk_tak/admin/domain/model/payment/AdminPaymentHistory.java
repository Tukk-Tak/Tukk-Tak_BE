package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentMethod;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;

import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 결제 내역 한 줄 (조회 전용 값)
 *  회원 닉네임은 회원, 플랜은 결제로 만든 구독 행에서 오고, 금액과 수단은 결제 행에서 온다.
 * */

public record AdminPaymentHistory(
        String orderId,
        Long memberId,
        String nickname,
        PlanName planName,
        int amount,
        PaymentMethod method,
        PaymentStatus status,       // 결제 완료(PAID) 또는 취소됨(CANCELED)
        LocalDateTime paidAt
) {
}
