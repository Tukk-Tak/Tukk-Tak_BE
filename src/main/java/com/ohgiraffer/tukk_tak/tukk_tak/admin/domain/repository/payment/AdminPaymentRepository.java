package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistoryPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentSummary;

import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 결제 조회 저장소 포트(인터페이스)
 * */

public interface AdminPaymentRepository {

    // 누적 매출과, 기간(시작 이상 끝 미만) 안의 매출을 합산한다
    AdminPaymentSummary summarize(LocalDateTime monthStart, LocalDateTime nextMonthStart);

    // 전체 회원의 결제 내역을 최신순으로 한 페이지 가져온다 (page는 0부터, keyword가 있으면 닉네임/이름으로 검색)
    AdminPaymentHistoryPage findHistory(String keyword, int page, int size);

}
