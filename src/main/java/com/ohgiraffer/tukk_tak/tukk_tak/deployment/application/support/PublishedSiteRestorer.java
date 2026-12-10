package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

/*
 * comment.
 *  발행본(Mongo) 복원 보상
 *  Mongo는 MySQL 트랜잭션에 묶이지 않아 바로 쓰이므로, 커밋이 안 되고 끝나면 이전 상태로 되돌린다.
 *  반드시 트랜잭션 안에서 불러야 한다. (배포, 배포 취소, 탈퇴 정리가 같이 쓴다)
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class PublishedSiteRestorer {

    private final PublishedSiteRepository publishedSiteRepository;

    // 배포용: 커밋이 안 되면 발행본을 이전 상태로 되돌린다 (이전 발행본이 없었으면 지운다)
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

    // 내리기용: 커밋이 안 되면 지웠던 발행본을 되살린다
    // 롤백 직후 다른 배포가 새 발행본을 이미 저장했을 수 있어서, 문서가 없을 때만 되살린다
    public void restoreDeletedUnlessCommitted(Long siteId, Optional<PublishedSite> previous) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED || previous.isEmpty()) {
                    return;
                }
                try {
                    publishedSiteRepository.saveIfAbsent(previous.get());
                } catch (RuntimeException e) {
                    log.error("[deployment] 삭제한 발행본 복원 실패 | siteId={}", siteId, e);
                }
            }
        });
    }

}
