package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftGenerateUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.event.AiDraftCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class AiDraftEventListener {

    private final AiDraftGenerateUsecase aiDraftGenerateUsecase;

    // 요청 트랜잭션이 커밋된 뒤에 비동기로 생성
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAiDraftCreated(AiDraftCreatedEvent event) {
        aiDraftGenerateUsecase.generateAiDraft(event.draftId());
    }
}
