package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.event.SubscriptionChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/*
 * comment.
 *  구독이 만료되거나 취소되면 새 플랜의 배포 한도를 넘는 사이트를 내린다.
 *  만료·취소 처리가 커밋된 뒤에 실행되고, 실패해도 그 처리에는 영향이 없어 로그만 남긴다.
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class DeploymentSubscriptionChangedListener {

    private final DeploymentTakeDownUsecase deploymentTakeDownUsecase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handle(SubscriptionChangedEvent event) {
        try {
            deploymentTakeDownUsecase.enforcePublishLimit(event.memberId());
        } catch (RuntimeException e) {
            log.error("[deployment] 배포 한도 초과 사이트 내리기 실패 | memberId={}", event.memberId(), e);
        }
    }

}
