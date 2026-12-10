package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.PublishedSite;

import java.util.Optional;

/*
 * comment.
 *  발행본 저장소 포트(인터페이스)
 * */

public interface PublishedSiteRepository {

    // 없으면 만들고, 있으면 테마와 화면 구성을 통째로 교체한다 (재배포)
    void save(PublishedSite publishedSite);

    Optional<PublishedSite> findBySiteId(Long siteId);

    void deleteBySiteId(Long siteId);

}
