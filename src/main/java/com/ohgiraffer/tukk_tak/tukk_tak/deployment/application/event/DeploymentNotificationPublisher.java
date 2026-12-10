package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.event;

import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/*
 * comment.
 *  배포 관련 알림 발행
 *  알림 리스너가 커밋 이후(AFTER_COMMIT)에만 동작해서, 반드시 트랜잭션 안에서 호출해야 한다.
 * */

@Component
@RequiredArgsConstructor
public class DeploymentNotificationPublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 배포 완료 (알림을 누르면 이동할 대상은 사이트)
    public void publishComplete(Long memberId, Long siteId) {
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.DEPLOY_COMPLETE, siteId, "사이트가 배포됐어요."));
    }

    // 배포 실패
    public void publishFail(Long memberId, Long siteId) {
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.DEPLOY_FAILED, siteId, "사이트 배포에 실패했어요. 잠시 후 다시 시도해 주세요."));
    }

}
