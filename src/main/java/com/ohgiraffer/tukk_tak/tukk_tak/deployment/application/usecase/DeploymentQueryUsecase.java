package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.SlugCheckResult;

/*
 * comment.
 *  배포 조회 입구
 * */

public interface DeploymentQueryUsecase {

    // 링크명을 쓸 수 있는지 확인한다 (siteId를 주면 그 사이트가 이미 쓰는 링크명은 쓸 수 있는 것으로 본다)
    SlugCheckResult checkSlug(Long memberId, String slug, Long siteId);

}
