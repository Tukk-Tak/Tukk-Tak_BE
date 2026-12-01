package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyProcessedException;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
public class AiDraft {

    private final Long id;
    private final Long version;
    private final Long memberId;
    private final Map<String, Object> input;
    private final LocalDateTime createdAt;
    private final Long usageSubscriptionId;
    private final LocalDate usageCycleStart;

    private AiDraftStatus status;
    private Map<String, Object> theme;
    private List<Map<String, Object>> rows;
    private String failReason;
    private LocalDateTime completedAt;

    @Builder
    private AiDraft(Long id, Long version, Long memberId, Map<String, Object> input, Long usageSubscriptionId, LocalDate usageCycleStart, AiDraftStatus status,
                    Map<String, Object> theme, List<Map<String, Object>> rows,
                    String failReason, LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.version = version;
        this.memberId = memberId;
        this.input = input;
        this.usageSubscriptionId = usageSubscriptionId;
        this.usageCycleStart = usageCycleStart;
        this.status = status;
        this.theme = theme;
        this.rows = rows;
        this.failReason = failReason;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    // 생성 요청
    public static AiDraft create(Long memberId, Long usageSubscriptionId, LocalDate usageCycleStart,
                                 Map<String, Object> input) {
        return AiDraft.builder()
                .memberId(memberId)
                .usageSubscriptionId(usageSubscriptionId)
                .usageCycleStart(usageCycleStart)
                .input(input)
                .status(AiDraftStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // 생성 성공
    public void complete(Map<String, Object> theme, List<Map<String, Object>> rows) {
        validatePending();
        this.status = AiDraftStatus.COMPLETED;
        this.theme = theme;
        this.rows = rows;
        this.completedAt = LocalDateTime.now();
    }

    // 생성 실패
    public void fail(String reason) {
        validatePending();
        this.status = AiDraftStatus.FAILED;
        this.failReason = reason;
        this.completedAt = LocalDateTime.now();
    }

    // 본인 draft인지 확인
    public boolean isOwnedBy(Long requesterId) {
        return memberId.equals(requesterId);
    }

    private void validatePending() {
        if (status != AiDraftStatus.PENDING) {
            throw new AiDraftAlreadyProcessedException("이미 처리가 끝난 AI 초안이에요.");
        }
    }
}
