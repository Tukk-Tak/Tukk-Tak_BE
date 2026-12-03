package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.AiUsageDailyJpaRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateAiUsageAdapter implements UpdateAiUsagePort {

    // 서버 시간대와 상관없이 한국 날짜 기준으로 구독 기간을 판단한다
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionJpaRepository subscriptionJpaRepository;
    private final AiUsageDailyJpaRepository aiUsageDailyJpaRepository;

    @Override
    @Transactional
    public Optional<AiUsageCharge> increaseAiUsage(Long memberId) {
        LocalDate today = LocalDate.now(SEOUL);
        SubscriptionJpaEntity subscription = currentSubscription(memberId, today);

        PlanName plan = subscription.getPlanName();
        LocalDate cycleStart = currentCycleStart(subscription, plan, today);
        int limit = PlanLimits.of(plan).aiUsageLimit();

        int updated = subscriptionJpaRepository.increaseAiUsage(subscription.getId(), cycleStart, limit);

        // 횟수가 실제로 올라갔을 때만 오늘 집계에도 반영한다 (같은 트랜잭션)
        if (updated > 0) {
            aiUsageDailyJpaRepository.increase(today);
        }

        return updated > 0
                ? Optional.of(new AiUsageCharge(subscription.getId(), cycleStart))
                : Optional.empty();
    }

    // 구독을 다시 고르지 않고 올렸던 구독과 주기 그대로 재사용
    // 만약에 ai 초안을 만들고 있는 도중에 구독 플랜을 변경했고 하필 그 ai 초안 생성이 실패했다면
    // ai 구독 횟수 차감은 새로 바꾼 구독 플랜 기준으로 되게 되니까 그걸 막기 위함
    // 자칫하면 ai 사용 횟수가 음수가 되거나 무료로 ai 초안 생성 기회를 한 번 더 주게 됨
    @Override
    @Transactional
    public void decreaseAiUsage(Long subscriptionId, LocalDate cycleStart) {
        int updated = subscriptionJpaRepository.decreaseAiUsage(subscriptionId, cycleStart);
        // 실제로 되돌렸을 때만 오늘 집계에서도 뺀다 (자정을 넘겨 실패하면 날짜가 하루 어긋날 수 있으나 0 아래로는 안 내려간다)
        if (updated > 0) {
            aiUsageDailyJpaRepository.decrease(LocalDate.now(SEOUL));
        }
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
        long months = ChronoUnit.MONTHS.between(YearMonth.from(startDate), YearMonth.from(today));
        LocalDate cycleStart = startDate.plusMonths(months);
        return cycleStart.isAfter(today) ? startDate.plusMonths(months - 1) : cycleStart;
    }
}