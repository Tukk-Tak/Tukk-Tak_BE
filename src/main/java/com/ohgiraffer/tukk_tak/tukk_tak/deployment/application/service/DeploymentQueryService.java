package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.policy.SlugPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.SlugCheckResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * comment.
 *  배포 조회 서비스
 *  링크명 확인은 배포 모달의 "사전 체크"일 뿐이고, 최종 방어는 DB UNIQUE 제약이다.
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeploymentQueryService implements DeploymentQueryUsecase {

    private final SlugPolicy slugPolicy;
    private final SitePublicationPort sitePublicationPort;

    @Override
    public SlugCheckResult checkSlug(Long memberId, String slug, Long siteId) {

        // 1. 형식과 예약어
        SlugCheckReason reason = slugPolicy.inspect(slug);
        if (reason != SlugCheckReason.AVAILABLE) {
            return new SlugCheckResult(slug, false, reason);
        }

        // 2. 내 사이트가 이미 쓰는 링크명이면 그대로 쓸 수 있다 (재배포)
        if (siteId != null) {
            boolean mine = sitePublicationPort.findSite(siteId)
                    .filter(site -> site.memberId().equals(memberId))
                    .map(site -> slug.equals(site.slug()))
                    .orElse(false);
            if (mine) {
                return new SlugCheckResult(slug, true, SlugCheckReason.AVAILABLE);
            }
        }

        // 3. 다른 사이트가 쓰는지
        if (sitePublicationPort.existsSlug(slug)) {
            return new SlugCheckResult(slug, false, SlugCheckReason.TAKEN);
        }
        return new SlugCheckResult(slug, true, SlugCheckReason.AVAILABLE);
    }

}
