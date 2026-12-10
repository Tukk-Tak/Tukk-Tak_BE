package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.event.SiteDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/*
 * comment.
 *  배포 중이던 사이트가 삭제되면 그 사이트의 배포 기록과 발행본을 정리한다.
 *  사이트 삭제가 커밋된 뒤에 실행되고, 실패해도 삭제 결과에는 영향이 없어 로그만 남긴다.
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class DeploymentSiteDeletedListener {

    private final DeploymentTakeDownUsecase deploymentTakeDownUsecase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handle(SiteDeletedEvent event) {
        try {
            deploymentTakeDownUsecase.cleanUpDeletedSite(event.siteId());
        } catch (RuntimeException e) {
            log.error("[deployment] 삭제된 사이트 정리 실패 | siteId={}", event.siteId(), e);
        }
    }

}
