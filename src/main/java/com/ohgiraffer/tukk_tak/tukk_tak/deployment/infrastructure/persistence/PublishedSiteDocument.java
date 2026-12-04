package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  발행본 Mongo 문서 (컬렉션 published_site, 사이트당 한 개)
 *  편집본(site_content)과 따로 두어서 자동저장과 배포가 서로 부딪치지 않는다.
 * */

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Document(collection = "published_site")
public class PublishedSiteDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private Long siteId;

    private Map<String, Object> theme;

    private List<Map<String, Object>> rows;

    private LocalDateTime publishedAt;

    public static PublishedSiteDocument of(Long siteId, Map<String, Object> theme,
                                           List<Map<String, Object>> rows, LocalDateTime publishedAt) {
        PublishedSiteDocument document = new PublishedSiteDocument();
        document.siteId = siteId;
        document.theme = theme;
        document.rows = rows;
        document.publishedAt = publishedAt;
        return document;
    }

    // 재배포: 테마와 화면 구성, 발행 시각을 통째로 교체한다
    public void update(Map<String, Object> theme, List<Map<String, Object>> rows, LocalDateTime publishedAt) {
        this.theme = theme;
        this.rows = rows;
        this.publishedAt = publishedAt;
    }


}
