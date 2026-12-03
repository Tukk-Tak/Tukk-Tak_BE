package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.sse;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.CommentConnector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@Component
@RequiredArgsConstructor
public class SseCommentConnector implements CommentConnector {

    private final CommentSseEmitterStore emitterStore;

    @Override
    public SseEmitter connect(Long postId) {
        SseEmitter emitter = emitterStore.add(postId);

        try {
            // 연결 확인용 첫 이벤트
            emitter.send(SseEmitter.event().name("connect").data("connected"));
        } catch (Exception e) {
            emitterStore.remove(postId, emitter);
            log.warn("댓글 SSE 연결 실패: postId={}", postId, e);
        }

        return emitter;
    }
}
