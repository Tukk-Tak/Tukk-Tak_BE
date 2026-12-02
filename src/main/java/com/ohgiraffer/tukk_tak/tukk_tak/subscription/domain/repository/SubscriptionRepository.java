package com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.Subscription;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  구독 저장소 포트(인터페이스)
 * */

public interface SubscriptionRepository {

    // 구독 저장 (지금은 새로 만드는 저장만 지원)
    Subscription save(Subscription subscription);

    // 오늘 이용 중인 구독들 (ACTIVE이고 시작일이 지났고 만료일이 지나지 않은 것)
    List<Subscription> findInUse(Long memberId, LocalDate today);

    // 지정한 플랜들 중 가장 늦은 만료일 (ACTIVE이고 아직 만료되지 않은 구독, 시작 전인 예약 구독 포함. 없으면 empty)
    Optional<LocalDate> findLatestEndDate(Long memberId, List<PlanName> planNames, LocalDate today);

    // 낮은 플랜의 남은 기간을 days일만큼 뒤로 민다 (fromDate 이후에 끝나는 ACTIVE 구독만, 아직 시작 안 한 구독은 시작일도 함께 민다)
    void pauseLowerPlans(Long memberId, List<PlanName> lowerPlans, LocalDate fromDate, int days);

    // AI 사용 횟수를 원자적으로 1 올린다. 한도에 걸려 못 올리면 false (주기가 바뀌었으면 0부터 다시 센다)
    boolean increaseAiUsage(Long subscriptionId, LocalDate cycleStart, int limit);

    // AI 사용 횟수를 1 되돌린다 (AI 호출이 실패했을 때). 주기가 이미 바뀌었으면 건드리지 않는다
    void decreaseAiUsage(Long subscriptionId, LocalDate cycleStart);

    // 아직 끝나지 않은 ACTIVE 구독을 시작일 순으로 (이용 중 + 대기 중. 구독 조회 화면이 한 번에 나눠 쓴다)
    List<Subscription> findUnexpired(Long memberId, LocalDate today);

    // 이용 중(ACTIVE)인 구독을 취소 상태로 바꾼다. 이미 취소됐거나 만료됐으면 false (결제 취소 웹훅 반영용)
    boolean cancel(Long subscriptionId, LocalDateTime canceledAt);

    // 만료일이 지났는데 아직 ACTIVE인 구독이 있는 회원들 (FREE는 만료일이 9999-12-31이라 걸리지 않는다)
    List<Long> findMemberIdsWithExpired(LocalDate today);

    // 만료일이 지난 ACTIVE 구독을 EXPIRED로 바꾼다 (몇 번 실행해도 결과가 같다)
    int markExpired(Long memberId, LocalDate today);

    // 지정한 날짜에 끝나는 ACTIVE 유료(FREE 제외) 구독들 (만료 임박 알림용)
    List<Subscription> findPaidEndingOn(LocalDate endDate);

}
