package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentHistoryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.payment.AdminPaymentSummaryResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.payment.AdminPaymentUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistoryPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentSummary;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.payment.AdminPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;

/*
 * comment.
 *  관리자 결제 조회 서비스
 *  이번 달은 한국 시간 기준 달의 1일 0시부터 다음 달 1일 0시 전까지다.
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminPaymentService implements AdminPaymentUsecase {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final AdminPaymentRepository adminPaymentRepository;

    @Override
    public AdminPaymentSummaryResult getPaymentSummary() {
        // 1. 이번 달 범위를 구한다 (시작 이상, 다음 달 시작 미만)
        YearMonth baseMonth = YearMonth.from(LocalDate.now(SEOUL));
        LocalDateTime monthStart = baseMonth.atDay(1).atStartOfDay();
        LocalDateTime nextMonthStart = baseMonth.plusMonths(1).atDay(1).atStartOfDay();

        // 2. 누적 매출과 이번 달 매출을 합산한다 (결제 완료 건만)
        AdminPaymentSummary summary = adminPaymentRepository.summarize(monthStart, nextMonthStart);

        return new AdminPaymentSummaryResult(summary.totalRevenue(), summary.monthlyRevenue(), baseMonth);
    }

    @Override
    public AdminPaymentHistoryResult getPaymentHistory(String keyword, int page, int size) {
        // 1. 결제 내역을 최신순으로 한 페이지 가져온다 (검색어가 있으면 닉네임/이름으로 거른다)
        AdminPaymentHistoryPage historyPage = adminPaymentRepository.findHistory(keyword, page, size);

        // 2. 전체 페이지 수를 계산한다 (나머지가 있으면 한 페이지 더)
        int totalPages = (int) ((historyPage.totalElements() + size - 1) / size);

        return new AdminPaymentHistoryResult(historyPage.content(), page, size,
                historyPage.totalElements(), totalPages);
    }

}
