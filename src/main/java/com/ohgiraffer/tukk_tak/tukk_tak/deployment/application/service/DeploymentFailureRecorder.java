package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support.DeploymentUrlResolver;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.DeploymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

/*
 * comment.
 *  배포 실패 기록을 남기고 알림을 보낸다
 *  배포 트랜잭션은 이미 롤백됐으므로 별도 트랜잭션으로 저장한다. (DeploymentExecutor와 다른 빈이라 새로 시작된다)
 * */

@Service
@RequiredArgsConstructor
public class DeploymentFailureRecorder {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DeploymentRepository deploymentRepository;
    private final DeploymentUrlResolver deploymentUrlResolver;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void record(Long memberId, Long siteId, String slug, Throwable cause) {

        // 1. 실패 사유 (관리자 오류 목록에 보인다. 원인 종류와 메시지만 남긴다)
        String reason = cause.getClass().getSimpleName() + ": " + cause.getMessage();

        // 2. 시도한 주소와 함께 FAILED 기록을 남긴다
        deploymentRepository.save(Deployment.failed(siteId, deploymentUrlResolver.resolve(slug), reason,
                LocalDateTime.now(SEOUL)));

        // 3. 배포 실패 알림 (커밋된 뒤에 발송된다)
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                memberId, NotificationType.DEPLOY_FAILED, siteId, "사이트 배포에 실패했어요. 잠시 후 다시 시도해 주세요."));
    }

}
