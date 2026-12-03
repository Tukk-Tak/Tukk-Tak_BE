package com.ohgiraffer.tukk_tak.tukk_tak.community.application.event;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.GetNicknamePort;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.model.Post;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.LikeRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LikeNotificationPublisher {

    private final ApplicationEventPublisher eventPublisher;
    private final LikeRepository likeRepository;
    private final GetNicknamePort getNicknamePort;

    // 글 작성자에게 알림 (본인 좋아요는 제외)
    public void publish(Post post, Long likerId) {
        if (post.getMemberId().equals(likerId)) {
            return;
        }

        String nickname = getNicknamePort.getNickname(likerId);
        long others = likeRepository.countOtherLikers(post.getId(), likerId, post.getMemberId());
        String who = others == 0 ? nickname + "님" : nickname + "님 외 " + others + "명";
        String message = who + "이 '" + post.getTitle() + "'에 좋아요를 눌렀어요";

        eventPublisher.publishEvent(new NotificationCreatingEvent(
                post.getMemberId(), NotificationType.LIKE, post.getId(), message));
    }
}