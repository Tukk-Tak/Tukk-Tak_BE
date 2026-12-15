package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.policy.SlugPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.PublicSiteLookupPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteSlugListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.PublicSiteQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.global.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * comment.
 *  배포된 사이트 조회 서비스
 *  공개 화면은 발행본만 읽는다. 어떤 이유로 볼 수 없든 응답은 같은 404로 보내서 링크명 존재 여부를 알 수 없게 한다.
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicSiteQueryService implements PublicSiteQueryUsecase {

    private final SlugPolicy slugPolicy;
    private final PublicSiteLookupPort publicSiteLookupPort;
    private final PublishedSiteRepository publishedSiteRepository;

    @Override
    public PublicSiteResult getPublicSite(String slug) {

        // 1. 형식이 틀린 링크명은 DB를 보지 않고 바로 404
        if (slugPolicy.inspect(slug) != SlugCheckReason.AVAILABLE) {
            throw notFound();
        }

        // 2. 배포 중이고 소유자가 정상인 사이트인지
        Long siteId = publicSiteLookupPort.findViewableSiteId(slug)
                .orElseThrow(PublicSiteQueryService::notFound);

        // 3. 배포한 시점의 발행본 (저장만 한 수정은 여기 없다)
        PublishedSite published = publishedSiteRepository.findBySiteId(siteId)
                .orElseThrow(PublicSiteQueryService::notFound);

        return new PublicSiteResult(slug, published.theme(), published.rows(), published.publishedAt());
    }

    @Override
    public PublicSiteSlugListResult getPublicSiteSlugs(int page, int size) {

        // 배포 중이고 소유자가 정상인 사이트의 링크명만 id 순으로 가져온다
        return publicSiteLookupPort.findViewableSlugs(page, size);
    }

    // 모든 "볼 수 없음"은 같은 문구로 응답한다
    private static ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("존재하지 않는 사이트예요.");
    }

}
