package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Site;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;

import java.util.List;
import java.util.Optional;

public interface SiteRepository {
    Site save(Site site);

    Optional<Site> findById(Long siteId);

    void deleteById(Long siteId);

    int countByMemberId(Long memberId);

    List<Site> findAllByMemberId(Long memberId);

    Optional<Site> findBySlug(String slug);

    boolean existsBySlug(String slug);

    int countByMemberIdAndStatus(Long memberId, SiteStatus status);

    List<Site> findAllByMemberIdAndStatus(Long memberId, SiteStatus status);
}
