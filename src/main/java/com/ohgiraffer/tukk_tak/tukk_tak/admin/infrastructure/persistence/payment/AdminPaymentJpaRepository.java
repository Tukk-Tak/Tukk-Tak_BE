package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.payment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.domain.model.PaymentStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.payment.infrastructure.persistence.PaymentJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 결제 조회용 Spring Data JPA 인터페이스 (payment, subscription, member를 한 번에 조인)
 *  paid_at 인덱스(idx_payment_paid_at)를 타서 별도 정렬 작업이 없다.
 * */

public interface AdminPaymentJpaRepository extends JpaRepository<PaymentJpaEntity, Long> {

    // 결제 완료(PAID)만 합산한다 (취소된 결제는 매출에서 빠진다)
    @Query("select coalesce(sum(p.amount), 0L) from PaymentJpaEntity p where p.status = :status")
    long sumAmount(@Param("status") PaymentStatus status);

    // 기간(시작 이상, 끝 미만) 안의 결제 완료 건만 합산한다
    @Query("select coalesce(sum(p.amount), 0L) from PaymentJpaEntity p "
            + "where p.status = :status and p.paidAt >= :from and p.paidAt < :to")
    long sumAmountBetween(@Param("status") PaymentStatus status,
                          @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    // 결제, 구독, 회원을 한 번의 조인으로 읽어 한 줄(AdminPaymentHistory)로 바로 만든다 (N+1 없음)
    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory("
            + "p.orderId, m.id, m.nickname, s.planName, p.amount, p.method, p.status, p.paidAt) "
            + "from PaymentJpaEntity p, SubscriptionJpaEntity s, MemberJpaEntity m "
            + "where p.subscriptionId = s.id and p.memberId = m.id "
            + "order by p.paidAt desc, p.id desc",
            countQuery = "select count(p) from PaymentJpaEntity p")
    Page<AdminPaymentHistory> findAllHistory(Pageable pageable);


    // 닉네임이나 이름에 검색어가 들어간 결제 내역 (pattern은 LikePattern으로 만든다, 이스케이프 문자는 !)
    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.payment.AdminPaymentHistory("
            + "p.orderId, m.id, m.nickname, s.planName, p.amount, p.method, p.status, p.paidAt) "
            + "from PaymentJpaEntity p, SubscriptionJpaEntity s, MemberJpaEntity m "
            + "where p.subscriptionId = s.id and p.memberId = m.id "
            + "and (m.nickname like :pattern escape '!' or m.name like :pattern escape '!') "
            + "order by p.paidAt desc, p.id desc",
            countQuery = "select count(p) from PaymentJpaEntity p, SubscriptionJpaEntity s, MemberJpaEntity m "
                    + "where p.subscriptionId = s.id and p.memberId = m.id "
                    + "and (m.nickname like :pattern escape '!' or m.name like :pattern escape '!')")
    Page<AdminPaymentHistory> searchHistory(@Param("pattern") String pattern, Pageable pageable);

}
