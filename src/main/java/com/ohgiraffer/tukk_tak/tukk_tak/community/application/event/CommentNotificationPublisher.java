package com.ohgiraffer.tukk_tak.tukk_tak.community.application.event;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.command.CreateCommentCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.GetNicknamePort;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.model.Post;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.CommentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.CommentRepository.CommentInfo;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentNotificationPublisher {

    private final ApplicationEventPublisher eventPublisher;
    private final CommentRepository commentRepository;
    private final GetNicknamePort getNicknamePort;

    // 댓글: 글 작성자 / 대댓글: 부모 댓글 작성자 + 글 작성자 (본인 제외, 같은 사람이면 한 번만)
    // 비공개 댓글 내용이 새지 않게
    public void publish(CreateCommentCommand command, Post post, CommentInfo parent) {
        String nickname = getNicknamePort.getNickname(command.memberId());

        notify(post.getMemberId(), command, post, nickname);

        if (parent != null && !parent.memberId().equals(post.getMemberId())) {
            notify(parent.memberId(), command, post, nickname);
        }
    }

    private void notify(Long receiverId, CreateCommentCommand command, Post post, String nickname) {
        if (receiverId.equals(command.memberId())) {
            return;
        }

        long others = commentRepository.countOtherCommenters(
                command.postId(), command.memberId(), receiverId);
        String who = others == 0 ? nickname + "님" : nickname + "님 외 " + others + "명";
        String message = who + "이 '" + post.getTitle() + "'에 댓글을 남겼어요";

        eventPublisher.publishEvent(new NotificationCreatingEvent(
                receiverId, NotificationType.COMMENT, command.postId(), message));
    }
}