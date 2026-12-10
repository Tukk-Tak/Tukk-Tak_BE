package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistoryPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentSummary;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.payment.AdminPaymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.common.LikePattern;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/*
 * comment.
 *  AdminPaymentRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class AdminPaymentRepositoryAdapter implements AdminPaymentRepository {

    private final AdminPaymentJpaRepository jpaRepository;

    @Override
    public AdminPaymentSummary summarize(LocalDateTime monthStart, LocalDateTime nextMonthStart) {
        long total = jpaRepository.sumAmount(PaymentStatus.PAID);
        long monthly = jpaRepository.sumAmountBetween(PaymentStatus.PAID, monthStart, nextMonthStart);
        return new AdminPaymentSummary(total, monthly);
    }

    @Override
    public AdminPaymentHistoryPage findHistory(String keyword, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<AdminPaymentHistory> result = (keyword == null)
                ? jpaRepository.findAllHistory(pageable)
                : jpaRepository.searchHistory(LikePattern.contains(keyword), pageable);
        return new AdminPaymentHistoryPage(result.getContent(), result.getTotalElements());
    }

}
