package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository.PublishedSiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*
 * comment.
 *  PublishedSiteRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class PublishedSiteRepositoryAdapter implements PublishedSiteRepository {

    private final SpringDataPublishedSiteRepository springDataRepository;

    @Override
    public void save(PublishedSite publishedSite) {
        // 이미 있으면 교체하고, 없으면 새로 만든다
        PublishedSiteDocument document = springDataRepository.findBySiteId(publishedSite.siteId())
                .map(existing -> {
                    existing.update(publishedSite.theme(), publishedSite.rows(), publishedSite.publishedAt());
                    return existing;
                })
                .orElseGet(() -> PublishedSiteDocument.of(publishedSite.siteId(), publishedSite.theme(),
                        publishedSite.rows(), publishedSite.publishedAt()));

        springDataRepository.save(document);
    }

    @Override
    public Optional<PublishedSite> findBySiteId(Long siteId) {
        return springDataRepository.findBySiteId(siteId)
                .map(doc -> new PublishedSite(doc.getSiteId(), doc.getTheme(), doc.getRows(),
                        doc.getPublishedAt()));
    }

    @Override
    public void deleteBySiteId(Long siteId) {
        springDataRepository.deleteBySiteId(siteId);
    }

}
