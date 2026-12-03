package com.ohgiraffer.tukk_tak.tukk_tak.community.presentation.event;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.CommentSender;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.event.CommentChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommentEventListener {

    private final CommentSender commentSender;

    // 커밋 후에 보내야 프론트가 다시 조회했을 때 변경이 보임
    @Async("commentSseExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(CommentChangedEvent event) {
        try {
            commentSender.send(event);
        } catch (Exception e) {
            log.warn("댓글 신호 전송 실패: postId={}", event.postId(), e);
        }
    }
}
