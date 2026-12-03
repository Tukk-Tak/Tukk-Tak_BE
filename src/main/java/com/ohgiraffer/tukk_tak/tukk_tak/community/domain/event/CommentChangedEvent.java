package com.ohgiraffer.tukk_tak.tukk_tak.community.domain.event;

public record CommentChangedEvent(
        Long postId,
        Long parentCommentId
) {
}
