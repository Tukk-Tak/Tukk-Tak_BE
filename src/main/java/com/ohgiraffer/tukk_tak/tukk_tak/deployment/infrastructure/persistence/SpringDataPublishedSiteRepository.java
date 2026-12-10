package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;

/*
 * comment.
 *  발행본 조회용 Spring Data Mongo 인터페이스
 * */

public interface SpringDataPublishedSiteRepository extends MongoRepository<PublishedSiteDocument, String> {

    Optional<PublishedSiteDocument> findBySiteId(Long siteId);

    @Query(value = "{ 'siteId': ?0 }", delete = true)
    void deleteBySiteId(Long siteId);

}
