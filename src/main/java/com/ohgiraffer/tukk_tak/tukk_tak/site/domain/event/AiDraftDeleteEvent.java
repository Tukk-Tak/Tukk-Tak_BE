package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.event;

public record AiDraftDeleteEvent (
        Long aiDraftId,
        Long memberId
) {
}