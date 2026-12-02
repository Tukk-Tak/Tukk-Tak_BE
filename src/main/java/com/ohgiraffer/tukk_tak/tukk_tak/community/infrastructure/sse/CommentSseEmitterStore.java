package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.sse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class CommentSseEmitterStore {

    // sse 연결 타임아웃 30분
    private static final long TIMEOUT_MILLIS = 30 * 60 * 1000L;

    // key: postId (그 글의 댓글창을 열어둔 연결들)
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter add(Long postId) {
        SseEmitter emitter = new SseEmitter(TIMEOUT_MILLIS);

        emitters.compute(postId, (id, list) -> {
            List<SseEmitter> target = list == null ? new CopyOnWriteArrayList<>() : list;
            target.add(emitter);
            return target;
        });

        emitter.onCompletion(() -> remove(postId, emitter));
        emitter.onTimeout(() -> remove(postId, emitter));
        emitter.onError(e -> remove(postId, emitter));
        return emitter;
    }

    public List<SseEmitter> get(Long postId) {
        return emitters.getOrDefault(postId, List.of());
    }

    public void remove(Long postId, SseEmitter emitter) {
        emitters.computeIfPresent(postId, (id, list) -> {
            list.remove(emitter);
            return list.isEmpty() ? null : list;
        });
    }
}