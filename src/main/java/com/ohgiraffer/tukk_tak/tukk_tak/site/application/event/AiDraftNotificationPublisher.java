package com.ohgiraffer.tukk_tak.tukk_tak.site.application.event;

import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiDraftNotificationPublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 생성 성공
    public void publishComplete(Long memberId, Long draftId) {
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.AI_COMPLETE, draftId, "AI 초안이 완성됐어요."));
    }

    // 생성 실패
    public void publishFail(Long memberId, Long draftId) {
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.AI_FAILED, draftId, "AI 초안을 만들지 못했어요. 사용 횟수는 차감되지 않았어요."));
    }
}
