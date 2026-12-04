package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentHistoryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentSummaryResult;

/*
 * comment.
 *  관리자 결제 조회 입구 (매출 요약, 결제 내역)
 * */

public interface AdminPaymentUsecase {

    // 누적 총 매출과 이번 달 매출을 조회한다
    AdminPaymentSummaryResult getPaymentSummary();

    // 전체 회원의 결제 내역을 최신순으로 한 페이지 조회한다 (keyword가 있으면 닉네임/이름으로 검색)
    AdminPaymentHistoryResult getPaymentHistory(String keyword, int page, int size);

}
