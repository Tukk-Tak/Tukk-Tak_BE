package com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.event;

import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/*
 * comment.
 *  구독 관련 알림 발행
 *  알림 리스너가 커밋 이후(AFTER_COMMIT)에만 동작해서, 반드시 트랜잭션 안에서 호출해야 한다.
 * */

@Component
@RequiredArgsConstructor
public class SubscriptionNotificationPublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 이용권 만료가 다가올 때 (알림을 눌러 이동할 대상은 없어서 targetId는 null)
    public void publishExpireSoon(Long memberId, PlanName planName, LocalDate endDate) {
        String message = planName.name() + " 이용권이 " + endDate.getMonthValue() + "월 "
                + endDate.getDayOfMonth() + "일에 만료돼요. 만료되면 이용 한도가 줄어들어요.";
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.PAYMENT_EXPIRE, null, message));
    }

}
