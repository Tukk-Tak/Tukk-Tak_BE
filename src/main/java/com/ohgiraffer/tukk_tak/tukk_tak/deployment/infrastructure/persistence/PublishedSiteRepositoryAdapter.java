package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.mongodb.DuplicateKeyException;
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

    // siteId에 걸린 UNIQUE 인덱스로 "없을 때만" 저장을 한 번에 처리한다
    @Override
    public boolean saveIfAbsent(PublishedSite publishedSite) {
        try {
            springDataRepository.insert(PublishedSiteDocument.of(publishedSite.siteId(), publishedSite.theme(),
                    publishedSite.rows(), publishedSite.publishedAt()));
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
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
