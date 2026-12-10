package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port;

import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  배포에 필요한 사이트 정보를 읽고 바꾸는 포트 (구현은 사이트 쪽 어댑터가 맡는다)
 * */

public interface SitePublicationPort {

    // 트랜잭션이 끝날 때까지 회원 행을 잠근다 (같은 회원의 동시 배포를 한 줄로 세운다)
    void lockOwner(Long memberId);

    Optional<SiteInfo> findSite(Long siteId);

    // 이미 어떤 사이트가 쓰는 링크명인지
    boolean existsSlug(String slug);

    // 회원이 지금 배포 중인 사이트 수
    int countPublished(Long memberId);

    // 사이트를 배포 상태로 바꾸고 링크명을 정한다
    void publish(Long siteId, Long memberId, String slug);

    // 사이트를 초안 상태로 내린다 (링크명은 그대로 둔다)
    void unpublish(Long siteId);

    // 회원이 지금 배포 중인 사이트 id 목록
    List<Long> findPublishedSiteIds(Long memberId);

    record SiteInfo(
            Long siteId,
            Long memberId,
            String slug,            // 아직 정하지 않았으면 null
            boolean published       // 지금 배포 중인지
    ) {
    }

}
