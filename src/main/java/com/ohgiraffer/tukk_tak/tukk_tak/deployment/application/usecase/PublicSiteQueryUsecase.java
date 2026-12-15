package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteSlugListResult;

/*
 * comment.
 *  배포된 사이트 조회 입구 (로그인 없이 누구나)
 * */

public interface PublicSiteQueryUsecase {

    // 링크명으로 배포된 사이트의 발행본을 조회한다 (볼 수 없으면 모두 같은 404)
    PublicSiteResult getPublicSite(String slug);

    // 공개된 사이트의 링크명과 배포 시각을 페이지 단위로 조회한다 (검색 노출용 사이트맵)
    PublicSiteSlugListResult getPublicSiteSlugs(int page, int size);

}
