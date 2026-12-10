package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.scheduler;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence.PublicSiteJpaRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * comment.
 *  매일 00:30(한국 시간)에 배포 중인 사이트를 가진 회원의 배포 한도를 다시 맞춘다.
 *  구독 변경이나 탈퇴 때 내리기가 실패해 남은 사이트를 여기서 다시 내린다. (구독 만료 처리 00:05 이후)
 *  회원 한 명이 실패해도 다른 회원은 계속 처리하고, 실패한 회원은 다음 실행 때 다시 잡힌다.
 *  서버가 한 대라는 전제다 (여러 대로 늘리면 중복 실행을 막는 락이 필요하다).
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class PublishLimitReconcileScheduler {

    private final PublicSiteJpaRepository publicSiteJpaRepository;
    private final DeploymentTakeDownUsecase deploymentTakeDownUsecase;

    @Scheduled(cron = "0 30 0 * * *", zone = "Asia/Seoul")
    public void reconcile() {
        List<Long> memberIds = publicSiteJpaRepository.findMemberIdsBySiteStatus(SiteStatus.PUBLISHED);

        int failed = 0;
        for (Long memberId : memberIds) {
            try {
                deploymentTakeDownUsecase.enforcePublishLimit(memberId);
            } catch (RuntimeException e) {
                failed++;
                log.error("[deployment] 배포 한도 재조정 실패 | memberId={}", memberId, e);
            }
        }
        log.info("[deployment] 배포 한도 재조정 | 대상={}, 실패={}", memberIds.size(), failed);
    }

}
