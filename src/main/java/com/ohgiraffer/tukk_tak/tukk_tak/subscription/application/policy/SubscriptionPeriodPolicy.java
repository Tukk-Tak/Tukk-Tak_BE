package com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

/*
 * comment.
 *  구독 기간 계산 규칙 (결제 미리보기, 결제 준비, 결제 승인이 모두 같은 규칙을 쓴다)
 *  시작일: 구매 플랜과 같거나 높은 플랜 중 가장 늦은 만료일 + 1일 (예약된 구독 포함), 없으면 오늘
 *  종료일: 시작일 + N개월 - 1일 (종료일 당일까지 이용)
 * */

@Component
@RequiredArgsConstructor
public class SubscriptionPeriodPolicy {

    // 서버 시간대와 상관없이 한국 날짜 기준으로 계산한다
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionRepository subscriptionRepository;

    public LocalDate resolveStartDate(Long memberId, PlanName purchased) {
        LocalDate today = LocalDate.now(SEOUL);
        List<PlanName> sameOrHigher = Arrays.stream(PlanName.values())
                .filter(plan -> plan.compareTo(purchased) >= 0)
                .toList();
        return subscriptionRepository.findLatestEndDate(memberId, sameOrHigher, today)
                .map(latestEnd -> latestEnd.plusDays(1))
                .orElse(today);
    }

    public LocalDate resolveEndDate(LocalDate startDate, int months) {
        return startDate.plusMonths(months).minusDays(1);
    }

}
