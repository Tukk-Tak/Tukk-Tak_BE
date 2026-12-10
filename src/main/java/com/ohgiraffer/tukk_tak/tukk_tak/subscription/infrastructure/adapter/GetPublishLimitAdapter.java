package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.GetPublishLimitPort;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;

/*
 * comment.
 *  GetPublishLimitPort 포트의 구현체
 *  오늘 이용 중인 구독 중 가장 높은 플랜의 배포 한도를 돌려준다. (PlanPolicyService와 같은 기준)
 *  이용 중인 구독이 없으면 FREE로 본다.
 * */

@Component
@RequiredArgsConstructor
public class GetPublishLimitAdapter implements GetPublishLimitPort {

    // 서버 시간대와 상관없이 한국 날짜 기준으로 구독 기간을 판단한다
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionJpaRepository subscriptionJpaRepository;

    @Override
    public int getPublishLimit(Long memberId) {
        PlanName plan = subscriptionJpaRepository
                .findInUse(memberId, SubscriptionStatus.ACTIVE, LocalDate.now(SEOUL))
                .stream()
                .map(SubscriptionJpaEntity::getPlanName)
                .max(Comparator.naturalOrder())
                .orElse(PlanName.FREE);

        return PlanLimits.of(plan).publishLimit();
    }

}
