package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment;

import java.util.List;

/*
 * comment.
 *  관리자 결제 내역 한 페이지 (도메인이 Spring Data의 Page를 알지 않도록 직접 만든 값)
 * */

public record AdminPaymentHistoryPage(
        List<AdminPaymentHistory> content,
        long totalElements          // 전체 결제 건수
) {
}
