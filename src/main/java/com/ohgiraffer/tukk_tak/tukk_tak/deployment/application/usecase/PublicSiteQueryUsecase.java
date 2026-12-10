package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.PublicSiteResult;

/*
 * comment.
 *  배포된 사이트 조회 입구 (로그인 없이 누구나)
 * */

public interface PublicSiteQueryUsecase {

    // 링크명으로 배포된 사이트의 발행본을 조회한다 (볼 수 없으면 모두 같은 404)
    PublicSiteResult getPublicSite(String slug);

}
