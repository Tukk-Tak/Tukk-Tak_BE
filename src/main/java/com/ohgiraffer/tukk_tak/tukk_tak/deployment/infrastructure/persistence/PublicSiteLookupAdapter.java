package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.OwnerStatusPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.PublicSiteLookupPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteSlugListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  PublicSiteLookupPort 포트의 구현체
 *  탈퇴 회원의 사이트는 내리기 처리가 실패했더라도 여기서 한 번 더 걸러진다.
 * */

@Component
@RequiredArgsConstructor
public class PublicSiteLookupAdapter implements PublicSiteLookupPort, OwnerStatusPort {

    private final PublicSiteJpaRepository jpaRepository;

    @Override
    public Optional<Long> findViewableSiteId(String slug) {
        return jpaRepository.findViewableSiteId(slug, SiteStatus.PUBLISHED, MemberStatus.ACTIVE);
    }

    // 공개해도 되는 사이트의 링크명과 배포 시각 (id 순, 페이지 단위)
    @Override
    public PublicSiteSlugListResult findViewableSlugs(int page, int size) {
        Page<PublicSiteJpaRepository.SlugRow> rows = jpaRepository.findViewableSlugs(
                SiteStatus.PUBLISHED, MemberStatus.ACTIVE, PageRequest.of(page, size));

        List<PublicSiteSlugListResult.Item> content = rows.getContent().stream()
                .map(row -> new PublicSiteSlugListResult.Item(row.getSlug(), row.getPublishedAt()))
                .toList();

        return new PublicSiteSlugListResult(content, page, size, rows.getTotalElements(), rows.getTotalPages());
    }

    @Override
    public boolean isActive(Long memberId) {
        return jpaRepository.isMemberInStatus(memberId, MemberStatus.ACTIVE);
    }

}
