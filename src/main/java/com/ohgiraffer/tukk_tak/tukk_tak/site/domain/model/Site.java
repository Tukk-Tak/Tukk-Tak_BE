package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.SiteForbiddenException;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Site {

    private final Long id;
    private final Long memberId;
    private String title;
    private final SiteCategory category;
    private SiteStatus status;
    private String slug;
    private LocalDateTime lastSavedAt;
    private LocalDateTime publishedAt;
    private final LocalDateTime createdAt;

    @Builder
    private Site(Long id, Long memberId, String title, SiteCategory category, SiteStatus status,
                 String slug, LocalDateTime lastSavedAt, LocalDateTime publishedAt,
                 LocalDateTime createdAt) {
        this.id = id;
        this.memberId = memberId;
        this.title = title;
        this.category = category;
        this.status = status;
        this.slug = slug;
        this.lastSavedAt = lastSavedAt;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
    }

    // 최초 저장: DRAFT 상태로 생성
    public static Site create(Long memberId, String title) {
        LocalDateTime now = LocalDateTime.now();
        return Site.builder()
                .memberId(memberId)
                .title(title)
                .category(SiteCategory.RESTAURANT)
                .status(SiteStatus.DRAFT)
                .lastSavedAt(now)
                .createdAt(now)
                .build();
    }

    // 수정 저장: 본인 사이트만 가능
    public void update(Long requesterId, String title) {
        validateOwner(requesterId);
        this.title = title;
        this.lastSavedAt = LocalDateTime.now(SEOUL);
    }

    // 배포: 링크명을 정하고 배포 상태로 바꾼다 (본인 사이트만 가능)
    public void publish(Long requesterId, String slug) {
        validateOwner(requesterId);
        this.slug = slug;
        this.status = SiteStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now(SEOUL);
    }

    // 내리기: 초안으로 돌리고 링크명은 그대로 둔다 (다시 배포하면 같은 주소를 쓴다)
    public void unpublish() {
        this.status = SiteStatus.DRAFT;
    }

    public void validateOwner(Long requesterId) {
        if (!memberId.equals(requesterId)) {
            throw new SiteForbiddenException("본인의 사이트만 이용할 수 있어요.");
        }
    }

    // 배포 반영 후에 다시 저장한 내용이 있는지
    public boolean hasUnpublishedChanges() {
        return status == SiteStatus.PUBLISHED
                && publishedAt != null
                && lastSavedAt.isAfter(publishedAt);
    }
    // 배포 시간보다 lastSavedAt이 더 늦다면 그건 배포 이후 뭔가 수정/저장이 있었다는 뜻

}
