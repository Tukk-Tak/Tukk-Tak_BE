package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.LockMemberPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Site;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  SitePublicationPort 포트의 구현체 (배포 쪽이 사이트를 읽고 배포 상태로 바꿀 수 있게 해 준다)
 *  호출하는 쪽(DeploymentExecutor)의 트랜잭션 안에서 동작한다.
 * */

@Component
@RequiredArgsConstructor
public class SitePublicationAdapter implements SitePublicationPort {

    private final SiteRepository siteRepository;
    private final LockMemberPort lockMemberPort;

    @Override
    public void lockOwner(Long memberId) {
        lockMemberPort.lockMember(memberId);
    }

    @Override
    public Optional<SiteInfo> findSite(Long siteId) {
        return siteRepository.findById(siteId)
                .map(site -> new SiteInfo(site.getId(), site.getMemberId(), site.getSlug(),
                        site.getStatus() == SiteStatus.PUBLISHED));
    }

    @Override
    public boolean existsSlug(String slug) {
        return siteRepository.existsBySlug(slug);
    }

    @Override
    public int countPublished(Long memberId) {
        return siteRepository.countByMemberIdAndStatus(memberId, SiteStatus.PUBLISHED);
    }

    @Override
    public void publish(Long siteId, Long memberId, String slug) {
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new IllegalStateException("사이트가 없어요. siteId=" + siteId));
        site.publish(memberId, slug);
        siteRepository.save(site);
    }

    @Override
    public void unpublish(Long siteId) {
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new IllegalStateException("사이트가 없어요. siteId=" + siteId));
        site.unpublish();
        siteRepository.save(site);
    }

    // 먼저 배포한 사이트가 앞에 온다 (배포 시각이 없으면 맨 뒤)
    @Override
    public List<Long> findPublishedSiteIds(Long memberId) {
        return siteRepository.findAllByMemberIdAndStatus(memberId, SiteStatus.PUBLISHED).stream()
                .sorted(Comparator.comparing(Site::getPublishedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(Site::getId)
                .toList();
    }

}
