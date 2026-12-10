package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.site;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GetDeploymentPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GetDeploymentPort.DeploymentSummary;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GetMemberPlanPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.site.SiteQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.SiteNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Site;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteContentRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteContentRepository.SiteContent;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SiteQueryService implements SiteQueryUsecase {

    private final SiteRepository siteRepository;
    private final SiteContentRepository siteContentRepository;
    private final GetMemberPlanPort getMemberPlanPort;
    private final GetDeploymentPort getDeploymentPort;
    private final AiDraftRepository aiDraftRepository;

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final int SITE_RETENTION_DAYS = 180;   // 사이트 초안의 배포 없이 저장 가능한 기간 180일
    private static final int AI_DRAFT_DISPLAY_DAYS = 7;   // AI 초안의 저장 없이 보관 가능한  기간 7일

    @Override
    public SiteListResult getSiteList(Long memberId) {

        // 저장한 사이트의 목록
        List<Site> sites = siteRepository.findAllByMemberId(memberId);
        // 구독 플랜에 따라 저장/배포가능한 사이트 수
        PlanLimits limit = PlanLimits.of(getMemberPlanPort.getPlan(memberId));

        // 사이트 전체 id 목록
        List<Long> siteIds = sites.stream().map(Site::getId).toList();
        // 배포된 사이트 목록
        List<Long> publishedIds = sites.stream()
                .filter(site -> site.getStatus() == SiteStatus.PUBLISHED)
                .map(Site::getId)
                .toList();

        Map<Long, SiteContent> contents = siteContentRepository.findAllBySiteIdIn(siteIds);
        Map<Long, DeploymentSummary> deployments = getDeploymentPort.getLatestDeployments(publishedIds);

        // 사이트 정보 + 베포 정보 가져오기
        List<SiteInfo> siteInfos = sites.stream()
                .map(site -> {
                   SiteContent content = contents.getOrDefault(
                            site.getId(), new SiteContent(Map.of(), List.of()));
                    DeploymentSummary deployment = deployments.get(site.getId());

                    return new SiteInfo(
                            site.getId(),
                            site.getTitle(),
                            site.getStatus(),
                            content.theme(),
                            content.rows(),
                            site.getLastSavedAt(),
                            deployment == null ? null : deployment.status(),
                            deployment == null ? null : deployment.url(),
                            deployment == null ? null : site.getSlug(),
                            deployment == null ? null : deployment.deployedAt(),
                            site.getStatus() == SiteStatus.DRAFT
                                    ? remainingDays(site.getCreatedAt()
                                    .atZone(ZoneId.systemDefault())
                                    .withZoneSameInstant(SEOUL)
                                    .toLocalDate(), SITE_RETENTION_DAYS)
                                    : null
                    );
                })
                .toList();

        // 저장하지 않은 완료된 AI 초안
        // 저장하면 삭제되고 안 건드리면 8일 뒤 삭제
        List<AiDraftInfo> aiDrafts = aiDraftRepository
                .findByMemberIdAndStatusOrderByIdDesc(memberId, AiDraftStatus.COMPLETED).stream()
                .map(draft -> new AiDraftInfo(
                        draft.getId(),
                        draft.getCreatedAt(),
                        // AiDraft는 서버 시간으로 저장돼서 서울 날짜로 변환
                        remainingDays(draft.getCreatedAt()
                                .atZone(ZoneId.systemDefault())
                                .withZoneSameInstant(SEOUL)
                                .toLocalDate(), AI_DRAFT_DISPLAY_DAYS)
                ))
                .toList();

        return new SiteListResult(
                sites.size(),
                limit.saveLimit(),
                publishedIds.size(),
                limit.publishLimit(),
                siteInfos,
                aiDrafts
        );
    }

    @Override
    public SiteDetailResult getSite(Long siteId, Long memberId) {

        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new SiteNotFoundException("존재하지 않는 사이트예요."));

        site.validateOwner(memberId);   // 본인 사이트가 아니면 403

        // 몽고에 문서가 없으면 빈 테마/빈 rows
        SiteContent content = siteContentRepository.findBySiteId(siteId)
                .orElse(new SiteContentRepository.SiteContent(Map.of(), List.of()));

        return new SiteDetailResult(
                site.getId(),
                site.getTitle(),
                site.getStatus(),
                content.theme(),
                content.rows(),
                site.getLastSavedAt(),
                site.hasUnpublishedChanges()
        );
    }

    // 삭제까지 남은 일수 계산
    private int remainingDays(LocalDate createdDate, int retentionDays) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(SEOUL), createdDate.plusDays(retentionDays));
        return (int) Math.max(days, 0);
    }
}
