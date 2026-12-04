package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory;

import java.util.List;

/*
 * comment.
 *  관리자 결제 내역 조회 결과 (한 페이지)
 * */

public record AdminPaymentHistoryResult(
        List<AdminPaymentHistory> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 결제 건수
        int totalPages          // 전체 페이지 수
) {
}
