package com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.event.SubscriptionNotificationPublisher;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/*
 * comment.
 *  만료 임박 알림을 회원 한 명씩 트랜잭션 안에서 발행한다.
 *  스케줄러는 트랜잭션이 없어서, 여기서 감싸지 않으면 알림 리스너(AFTER_COMMIT)가 이벤트를 받지 못하고 버린다.
 * */

@Component
@RequiredArgsConstructor
public class SubscriptionExpiryNotifier {

    private final SubscriptionNotificationPublisher notificationPublisher;

    @Transactional
    public void notifyExpireSoon(Long memberId, PlanName planName, LocalDate endDate) {
        notificationPublisher.publishExpireSoon(memberId, planName, endDate);
    }

}
