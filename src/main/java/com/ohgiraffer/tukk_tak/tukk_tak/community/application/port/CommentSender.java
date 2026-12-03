package com.ohgiraffer.tukk_tak.tukk_tak.community.application.port;

import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.event.CommentChangedEvent;

public interface CommentSender {
    void send(CommentChangedEvent event);

}
