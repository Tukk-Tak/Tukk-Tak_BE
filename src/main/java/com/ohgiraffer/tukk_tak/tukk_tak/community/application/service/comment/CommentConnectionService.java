package com.ohgiraffer.tukk_tak.tukk_tak.community.application.service.comment;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.CommentConnector;
import com.ohgiraffer.tukk_tak.tukk_tak.community.application.usecase.comment.CommentConnectionUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.exception.PostNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@RequiredArgsConstructor
public class CommentConnectionService implements CommentConnectionUsecase {

    private final PostRepository postRepository;
    private final CommentConnector commentConnector;

    @Override
    public SseEmitter makeConnection(Long postId) {
        // 없거나 삭제된 글은 구독 불가
        postRepository.findById(postId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new PostNotFoundException("게시글을 찾을 수 없어요."));

        return commentConnector.connect(postId);
    }
}
