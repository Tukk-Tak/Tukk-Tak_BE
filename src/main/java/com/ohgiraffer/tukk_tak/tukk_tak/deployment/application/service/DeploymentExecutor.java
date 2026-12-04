package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command.DeployCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.GetSiteContentPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.DeploymentResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support.DeploymentUrlResolver;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentException;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.DeploymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.exception.ResourceNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationCreatingEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.usecase.PlanPolicyUsecase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

/*
 * comment.
 *  배포를 한 번의 트랜잭션으로 실행한다
 *  실패하면 전부 롤백되고, 실패 기록은 이 클래스를 부른 DeploymentCommandService가 따로 남긴다.
 *  MySQL을 먼저 저장하고 Mongo(발행본)는 마지막에 저장한다. Mongo에서 예외가 나면 MySQL도 같이 롤백된다.
 * */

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
    private final ApplicationEventPublisher eventPublisher;

    public DeploymentResult execute(DeployCommand command) {

        // 1. 같은 회원의 동시 배포를 한 줄로 세운다 (잠금보다 앞에 DB 조회를 넣지 말 것: REPEATABLE READ라 옛날 개수가 읽힌다)
        sitePublicationPort.lockOwner(command.memberId());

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
        publishedSiteRepository.save(new PublishedSite(command.siteId(), content.theme(), content.rows(), now));

        // 7. 배포 완료 알림 (커밋된 뒤에 발송된다)
        eventPublisher.publishEvent(new NotificationCreatingEvent(
                command.memberId(), NotificationType.DEPLOY_COMPLETE, command.siteId(), "사이트가 배포됐어요."));

        return new DeploymentResult(command.siteId(), command.slug(), url, now);
    }

}
