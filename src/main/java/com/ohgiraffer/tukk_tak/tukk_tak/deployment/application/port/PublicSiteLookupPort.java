package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteSlugListResult;

import java.util.Optional;

/*
 * comment.
 *  링크명으로 "지금 공개해도 되는 사이트"를 찾는 포트
 *  배포 중(PUBLISHED)이고 소유자가 정상(ACTIVE) 회원인 사이트만 찾아 준다.
 * */

public interface PublicSiteLookupPort {

    // 공개해도 되는 사이트의 id (없으면 비어 있다)
    Optional<Long> findViewableSiteId(String slug);

    // 공개해도 되는 사이트의 링크명과 배포 시각 (id 순, 페이지 단위)
    PublicSiteSlugListResult findViewableSlugs(int page, int size);

}
