package com.ohgiraffer.tukk_tak.tukk_tak.community.application.usecase.comment;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface CommentConnectionUsecase {
    SseEmitter makeConnection(Long postId);

}
