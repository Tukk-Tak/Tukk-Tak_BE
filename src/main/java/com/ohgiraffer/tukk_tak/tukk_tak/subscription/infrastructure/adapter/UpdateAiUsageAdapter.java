package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

@Component
@RequiredArgsConstructor
public class UpdateAiUsageAdapter implements UpdateAiUsagePort {

    // 서버 시간대와 상관없이 한국 날짜 기준으로 구독 기간을 판단한다
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionJpaRepository subscriptionJpaRepository;

    @Override
    @Transactional
    public boolean increaseAiUsage(Long memberId) {
        LocalDate today = LocalDate.now(SEOUL);
        SubscriptionJpaEntity subscription = currentSubscription(memberId, today);

        PlanName plan = subscription.getPlanName();
        LocalDate cycleStart = currentCycleStart(subscription, plan, today);
        int limit = PlanLimits.of(plan).aiUsageLimit();

        int updated = subscriptionJpaRepository.increaseAiUsage(subscription.getId(), cycleStart, limit);
        return updated > 0;
    }

    @Override
    @Transactional
    public void decreaseAiUsage(Long memberId) {
        LocalDate today = LocalDate.now(SEOUL);
        SubscriptionJpaEntity subscription = currentSubscription(memberId, today);

        LocalDate cycleStart = currentCycleStart(subscription, subscription.getPlanName(), today);
        subscriptionJpaRepository.decreaseAiUsage(subscription.getId(), cycleStart);
    }

    // 오늘 이용 중인 구독 중 가장 높은 플랜
    private SubscriptionJpaEntity currentSubscription(Long memberId, LocalDate today) {
        return subscriptionJpaRepository.findInUse(memberId, SubscriptionStatus.ACTIVE, today).stream()
                .max(Comparator.comparing(SubscriptionJpaEntity::getPlanName))
                .orElseThrow(() -> new IllegalStateException("이용 중인 구독이 없습니다. memberId=" + memberId));
    }

    // 이번 주기의 시작일
    // 리셋이 없는 플랜(FREE)은 평생 1회라 구독 시작일로 고정하고 유료는 시작일부터 한 달 단위로
    private LocalDate currentCycleStart(SubscriptionJpaEntity subscription, PlanName plan, LocalDate today) {
        LocalDate startDate = subscription.getStartDate();
        if (!PlanLimits.of(plan).aiResets()) {
            return startDate;
        }
        long months = ChronoUnit.MONTHS.between(startDate, today);
        return startDate.plusMonths(months);
    }
}