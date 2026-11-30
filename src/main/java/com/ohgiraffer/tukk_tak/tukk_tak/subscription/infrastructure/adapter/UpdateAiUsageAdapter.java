package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanLimit;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class UpdateAiUsageAdapter implements UpdateAiUsagePort {

    private final SubscriptionJpaRepository subscriptionJpaRepository;

    @Override
    @Transactional
    public boolean increaseAiUsage(Long memberId) {
        LocalDate today = LocalDate.now();
        SubscriptionJpaEntity subscription = subscriptionJpaRepository
                .findInUse(memberId, SubscriptionStatus.ACTIVE, today).get(0);

        PlanName plan = subscription.getPlanName();
        LocalDate cycleStart = currentCycleStart(subscription, plan, today);
        int limit = PlanLimit.of(plan).aiLimit();

        int updated = subscriptionJpaRepository.increaseAiUsage(subscription.getId(), cycleStart, limit);
        return updated > 0;
    }

    @Override
    @Transactional
    public void decreaseAiUsage(Long memberId) {
        LocalDate today = LocalDate.now();
        SubscriptionJpaEntity subscription = subscriptionJpaRepository
                .findInUse(memberId, SubscriptionStatus.ACTIVE, today).get(0);

        LocalDate cycleStart = currentCycleStart(subscription, subscription.getPlanName(), today);
        subscriptionJpaRepository.decreaseAiUsage(subscription.getId(), cycleStart);
    }

    // 이번 주기의 시작일
    // FREE는 평생 1회라 구독 시작일로 고정하고 유료는 시작일부터 한 달 단위로
    private LocalDate currentCycleStart(SubscriptionJpaEntity subscription, PlanName plan, LocalDate today) {
        LocalDate startDate = subscription.getStartDate();
        if (plan == PlanName.FREE) {
            return startDate;
        }
        long months = ChronoUnit.MONTHS.between(startDate, today);
        return startDate.plusMonths(months);
    }
}