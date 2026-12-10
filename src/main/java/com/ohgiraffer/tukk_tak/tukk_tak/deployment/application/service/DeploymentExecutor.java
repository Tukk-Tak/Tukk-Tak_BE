package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.event.DeploymentNotificationPublisher;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command.DeployCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.GetSiteContentPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.OwnerStatusPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.DeploymentResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support.DeploymentUrlResolver;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support.PublishedSiteRestorer;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentException;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.DeploymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.exception.ResourceNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.usecase.PlanPolicyUsecase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

/*
 * comment.
 *  배포를 한 번의 트랜잭션으로 실행한다
 *  실패하면 MySQL은 전부 롤백되고, 실패 기록은 이 클래스를 부른 DeploymentCommandService가 따로 남긴다.
 *  MySQL을 먼저 저장하고 Mongo(발행본)는 마지막에 저장한다. Mongo는 이 트랜잭션에 묶이지 않아 바로 쓰이므로,
 *  발행본을 쓰기 전에 이전 발행본을 읽어 두고, 커밋이 되지 않고 끝나면(롤백 또는 커밋 실패) 이전 상태로 되돌린다.
 * */

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DeploymentExecutor {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SitePublicationPort sitePublicationPort;
    private final GetSiteContentPort getSiteContentPort;
    private final PlanPolicyUsecase planPolicyUsecase;
    private final DeploymentRepository deploymentRepository;
    private final PublishedSiteRepository publishedSiteRepository;
    private final DeploymentUrlResolver deploymentUrlResolver;
    private final DeploymentNotificationPublisher deploymentNotificationPublisher;
    private final PublishedSiteRestorer publishedSiteRestorer;
    private final OwnerStatusPort ownerStatusPort;

    public DeploymentResult execute(DeployCommand command) {

        // 1. 같은 회원의 동시 배포를 한 줄로 세운다 (잠금보다 앞에 DB 조회를 넣지 말 것: REPEATABLE READ라 옛날 개수가 읽힌다)
        //    잠근 뒤에 정상 회원인지 본다 (탈퇴 정리가 끝난 뒤 대기하던 배포가 저장되지 않게)
        sitePublicationPort.lockOwner(command.memberId());
        if (!ownerStatusPort.isActive(command.memberId())) {
            throw new ResourceNotFoundException("존재하지 않는 사이트예요.");
        }

        // 2. 사이트 조회 (본인 사이트가 아니면 없는 사이트로 본다)
        SitePublicationPort.SiteInfo site = sitePublicationPort.findSite(command.siteId())
                .filter(found -> found.memberId().equals(command.memberId()))
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 사이트예요."));

        // 3. 플랜, 사업자 인증, 배포 개수 (이미 배포 중이면 재배포라 자기 자신은 빼고 센다)
        int otherPublishedCount = sitePublicationPort.countPublished(command.memberId()) - (site.published() ? 1 : 0);
        planPolicyUsecase.checkCanPublish(command.memberId(), otherPublishedCount);

        // 4. 링크명: 처음 정할 때는 다른 사이트가 안 쓰는지, 이미 정했다면 같은 링크명인지 본다
        if (site.slug() == null) {
            if (sitePublicationPort.existsSlug(command.slug())) {
                throw DeploymentException.slugTaken();
            }
        } else if (!site.slug().equals(command.slug())) {
            throw DeploymentException.slugChangeNotAllowed();
        }

        // 5. 복사할 편집본
        GetSiteContentPort.SiteContent content = getSiteContentPort.getContent(command.siteId())
                .orElseThrow(DeploymentException::contentNotFound);

        // 6. 저장: 예전에 공개 중이던 배포를 닫고, 사이트를 배포 상태로 바꾸고, 새 기록을 남긴 뒤 발행본을 마지막에 저장한다
        LocalDateTime now = LocalDateTime.now(SEOUL);
        String url = deploymentUrlResolver.resolve(command.slug());

        deploymentRepository.closeAllActiveBySiteId(command.siteId(), now);
        sitePublicationPort.publish(command.siteId(), command.memberId(), command.slug());
        deploymentRepository.save(Deployment.success(command.siteId(), url, now));

        // 발행본은 Mongo라 트랜잭션에 묶이지 않는다: 쓰기 전에 이전 발행본을 기억해 두고, 커밋이 안 되면 되돌린다
        restorePublishedSiteUnlessCommitted(command.siteId(),
                publishedSiteRepository.findBySiteId(command.siteId()));
        publishedSiteRepository.save(new PublishedSite(command.siteId(), content.theme(), content.rows(), now));

        // 7. 배포 완료 알림 (커밋된 뒤에 발송된다)
        deploymentNotificationPublisher.publishComplete(command.memberId(), command.siteId());
        return new DeploymentResult(command.siteId(), command.slug(), url, now);
    }

    // 트랜잭션이 커밋으로 끝나지 않으면 발행본을 이전 상태로 되돌린다 (이전 발행본이 없었으면 지운다)
    private void restorePublishedSiteUnlessCommitted(Long siteId, Optional<PublishedSite> previous) {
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
