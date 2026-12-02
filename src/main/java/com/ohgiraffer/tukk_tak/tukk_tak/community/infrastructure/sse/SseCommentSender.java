package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.sse;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.CommentSender;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.event.CommentChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@Component
@RequiredArgsConstructor
public class SseCommentSender implements CommentSender {

    private final CommentSseEmitterStore emitterStore;

    @Override
    public void send(CommentChangedEvent event) {
        Long postId = event.postId();

        for (SseEmitter emitter : emitterStore.get(postId)) {
            try {
                emitter.send(SseEmitter.event().name("comment").data(event));
            } catch (Exception e) {
                // 끊긴 연결 정리
                emitterStore.remove(postId, emitter);
                log.warn("댓글 SSE 전송 실패: postId={}", postId, e);
            }
        }
    }
}