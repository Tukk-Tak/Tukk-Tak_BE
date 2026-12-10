package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  발행본 (배포하는 순간의 편집본을 복사해 둔 것, 공개 화면은 이것만 읽는다)
 *  배포 후에 초안을 고쳐도 다시 배포하기 전까지는 바뀌지 않는다.
 * */

public record PublishedSite(
        Long siteId,                        // 사이트 번호
        Map<String, Object> theme,          // 테마 (편집본에서 복사)
        List<Map<String, Object>> rows,     // 화면 구성 (편집본에서 복사)
        LocalDateTime publishedAt           // 발행한 시각
) {
}
