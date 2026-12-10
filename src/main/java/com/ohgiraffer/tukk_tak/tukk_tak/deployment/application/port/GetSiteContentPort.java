package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * comment.
 *  사이트의 편집본을 읽는 포트 (구현은 사이트 쪽 어댑터가 맡는다)
 *  배포할 때 편집본을 발행본으로 복사하려고 쓴다.
 * */

public interface GetSiteContentPort {

    // 사이트의 편집본 (편집본이 없으면 비어 있다)
    Optional<SiteContent> getContent(Long siteId);

    record SiteContent(
            Map<String, Object> theme,
            List<Map<String, Object>> rows
    ) {
    }

}
