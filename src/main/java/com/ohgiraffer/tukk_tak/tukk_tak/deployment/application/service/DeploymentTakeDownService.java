package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.GetPublishLimitPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.OwnerStatusPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support.PublishedSiteRestorer;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentException;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.DeploymentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeploymentTakeDownService implements DeploymentTakeDownUsecase {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SitePublicationPort sitePublicationPort;
    private final DeploymentRepository deploymentRepository;
    private final PublishedSiteRepository publishedSiteRepository;
    private final PublishedSiteRestorer publishedSiteRestorer;
    private final GetPublishLimitPort getPublishLimitPort;
    private final OwnerStatusPort ownerStatusPort;

    @Override
    @Transactional
    public void cancel(Long memberId, Long siteId) {

        // 1. 같은 회원의 동시 배포·취소를 한 줄로 세운다 (잠금보다 앞에 DB 조회를 넣지 말 것)
        sitePublicationPort.lockOwner(memberId);

        // 2. 사이트 조회 (본인 사이트가 아니면 없는 사이트로 본다)
        SitePublicationPort.SiteInfo site = sitePublicationPort.findSite(siteId)
                .filter(found -> found.memberId().equals(memberId))
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 사이트예요."));

        // 3. 배포 중인 사이트만 취소할 수 있다
        if (!site.published()) {
            throw DeploymentException.notPublished();
        }

        // 4. 내리기
        takeDown(siteId);
    }

    @Override
    @Transactional
    public void takeDownAllByMember(Long memberId) {

        // 1. 같은 회원의 동시 배포와 순서를 맞춘다 (배포와 같은 잠금을 쓴다)
        sitePublicationPort.lockOwner(memberId);

        // 2. 배포 중인 사이트를 모두 내린다 (하나라도 실패하면 전부 롤백되고 발행본도 되돌아간다)
        for (Long siteId : sitePublicationPort.findPublishedSiteIds(memberId)) {
            takeDown(siteId);
        }
    }

    // 구독 변경이 커밋된 뒤에 불리므로 새 트랜잭션으로 연다
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enforcePublishLimit(Long memberId) {

        // 1. 같은 회원의 동시 배포·취소와 순서를 맞춘다
        sitePublicationPort.lockOwner(memberId);

        // 2. 지금 플랜이 허용하는 배포 수 (탈퇴한 회원은 0이라 전부 내려간다)
        int limit = ownerStatusPort.isActive(memberId) ? getPublishLimitPort.getPublishLimit(memberId) : 0;

        // 3. 배포 중인 사이트 (먼저 배포한 순서)
        List<Long> publishedIds = sitePublicationPort.findPublishedSiteIds(memberId);

        // 4. 한도를 넘는 사이트(나중에 배포한 것)를 내린다
        for (int i = limit; i < publishedIds.size(); i++) {
            takeDown(publishedIds.get(i));
        }
    }

    // 사이트 행이 이미 지워진 뒤라서, 호출한 쪽 트랜잭션이 끝난 상태에서도 쓸 수 있게 새 트랜잭션으로 연다
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void cleanUpDeletedSite(Long siteId) {

        // 1. 열려 있는 배포 기록을 닫고
        deploymentRepository.closeAllActiveBySiteId(siteId, LocalDateTime.now(SEOUL));

        // 2. 발행본을 지운다 (Mongo는 마지막)
        publishedSiteRepository.deleteBySiteId(siteId);
    }

    // 초안으로 돌리고, 열린 배포 기록을 닫고, 발행본을 지운다
    private void takeDown(Long siteId) {
        sitePublicationPort.unpublish(siteId);
        deploymentRepository.closeAllActiveBySiteId(siteId, LocalDateTime.now(SEOUL));

        // 발행본은 Mongo라 바로 지워지므로, 이전 상태를 기억해 두고 커밋이 안 되면 되돌린다
        publishedSiteRestorer.restoreDeletedUnlessCommitted(siteId, publishedSiteRepository.findBySiteId(siteId));
        publishedSiteRepository.deleteBySiteId(siteId);
    }


}
