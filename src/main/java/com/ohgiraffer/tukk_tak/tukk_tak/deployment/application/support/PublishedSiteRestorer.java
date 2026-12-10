package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class PublishedSiteRestorer {

    private final PublishedSiteRepository publishedSiteRepository;

    // 트랜잭션이 커밋으로 끝나지 않으면 발행본을 이전 상태로 되돌린다 (이전 발행본이 없었으면 지운다)
    public void restoreUnlessCommitted(Long siteId, Optional<PublishedSite> previous) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    return;
                }
                try {
                    if (previous.isPresent()) {
                        publishedSiteRepository.save(previous.get());
                    } else {
                        publishedSiteRepository.deleteBySiteId(siteId);
                    }
                } catch (RuntimeException e) {
                    log.error("[deployment] 발행본 복원 실패 | siteId={}", siteId, e);
                }
            }
        });
    }

}
