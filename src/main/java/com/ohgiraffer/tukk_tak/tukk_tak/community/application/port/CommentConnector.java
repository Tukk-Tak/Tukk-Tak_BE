package com.ohgiraffer.tukk_tak.tukk_tak.community.application.port;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface CommentConnector {
    SseEmitter connect(Long postId);
}
