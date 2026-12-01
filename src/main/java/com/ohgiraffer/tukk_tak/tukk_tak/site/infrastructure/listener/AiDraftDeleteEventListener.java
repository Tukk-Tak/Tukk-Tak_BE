package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.event.AiDraftDeleteEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiDraftDeleteEventListener {

    /* Mongo db는 트랜잭션에 묶이지 않음
    * 그래서 ai 초안 삭제 시에 sql을 먼저 없애고 마지막에 몽고를 지우고서
    * 만약 몽고에서 실패하면 sql 트랜잭션이 롤백되도록 하려고 했는데
    * sql 지우기 성공하고 몽고 삭제까지 성공하고서 만약 커밋이 실패한다면
    * mysql만 롤백되고 몽고는 롤백이 안 됨
    * 그래서 그냥 안전하게 mysql이 커밋되고 나서 몽고를 삭제하도록 하는 이벤트를 호출  */

    private final AiDraftRepository aiDraftRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(AiDraftDeleteEvent event) {
        try {
            aiDraftRepository.findById(event.aiDraftId())
                    .filter(draft -> draft.isOwnedBy(event.memberId()))
                    .filter(draft -> draft.getStatus() == AiDraftStatus.COMPLETED)
                    .ifPresent(draft -> aiDraftRepository.deleteById(draft.getId()));
        } catch (Exception e) {
            log.warn("저장한 AI 초안 삭제에 실패했어요. aiDraftId={}", event.aiDraftId(), e);
        }
    }
}