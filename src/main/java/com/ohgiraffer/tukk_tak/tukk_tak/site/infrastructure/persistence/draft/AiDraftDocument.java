package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Document(collection = "ai_draft")
// 초안 여러 개 동시 생성 막는 인덱스
// 회원당 PENDING 상태의 AI 초안은 최대 1개
@CompoundIndex(
        name = "uk_ai_draft_member_pending",
        def = "{'memberId': 1}",
        unique = true,
        partialFilter = "{'status': 'PENDING'}"
)
public class AiDraftDocument {

    /**
     * 얘가 JpaEntity랑 같은 역할
     * 몽고 DB의 JpaEntity
     * */

    @Id
    private Long id;

    @Version
    private Long version;

    private Long memberId;

    private Long usageSubscriptionId;

    private LocalDate usageCycleStart;

    private Map<String, Object> input;

    private AiDraftStatus status;

    private Map<String, Object> theme;

    private List<Map<String, Object>> rows;

    private String failReason;

    // 생성 후 8일이 지나면 Mongo가 자동으로 삭제
    @Indexed(expireAfter = "8d")
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    public static AiDraftDocument fromDomain(AiDraft aiDraft) {
        AiDraftDocument document = new AiDraftDocument();
        document.id = aiDraft.getId();
        document.version = aiDraft.getVersion();
        document.memberId = aiDraft.getMemberId();
        document.usageSubscriptionId = aiDraft.getUsageSubscriptionId();
        document.usageCycleStart = aiDraft.getUsageCycleStart();
        document.input = aiDraft.getInput();
        document.status = aiDraft.getStatus();
        document.theme = aiDraft.getTheme();
        document.rows = aiDraft.getRows();
        document.failReason = aiDraft.getFailReason();
        document.createdAt = aiDraft.getCreatedAt();
        document.completedAt = aiDraft.getCompletedAt();
        return document;
    }

    public AiDraft toDomain() {
        return AiDraft.builder()
                .id(id)
                .version(version)
                .memberId(memberId)
                .usageSubscriptionId(usageSubscriptionId)
                .usageCycleStart(usageCycleStart)
                .input(input)
                .status(status)
                .theme(theme)
                .rows(rows)
                .failReason(failReason)
                .createdAt(createdAt)
                .completedAt(completedAt)
                .build();
    }

    public void assignId(Long id) {
        this.id = id;
    }
}