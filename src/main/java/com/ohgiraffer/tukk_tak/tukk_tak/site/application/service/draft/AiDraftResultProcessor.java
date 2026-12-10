package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.event.AiDraftNotificationPublisher;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;


@Component
@RequiredArgsConstructor
public class AiDraftResultProcessor {

    private final AiDraftRepository aiDraftRepository;
    private final UpdateAiUsagePort updateAiUsagePort;
    private final AiDraftNotificationPublisher aiDraftNotificationPublisher;

/*  AI 초안 생성 결과에 따른 처리를 하는 클래스
 *  Mongo는 트랜잭션에 묶이지 않아서 저장을 맨 마지막에 두고
 *  Mongo 저장이 실패하면 횟수 되돌리기와 알림도 같이 취소
 * */

    // 생성 성공 - 결과 저장 + 완료 알림
    @Transactional
    public void complete(Long draftId, Map<String, Object> theme, List<Map<String, Object>> rows) {
        AiDraft draft = findDraft(draftId);
        draft.complete(theme, rows);

        aiDraftNotificationPublisher.publishComplete(draft.getMemberId(), draft.getId());
        aiDraftRepository.save(draft);
    }

    // 생성 실패 - 횟수 되돌리기 + 실패 알림 + 실패 저장
    @Transactional
    public void fail(Long draftId, String message) {
        AiDraft draft = findDraft(draftId);
        draft.fail(message);

        updateAiUsagePort.decreaseAiUsage(draft.getUsageSubscriptionId(), draft.getUsageCycleStart());
        aiDraftNotificationPublisher.publishFail(draft.getMemberId(), draft.getId(), message);
        aiDraftRepository.save(draft);
    }

    private AiDraft findDraft(Long draftId) {
        return aiDraftRepository.findById(draftId)
                .orElseThrow(() -> new IllegalStateException("AI 초안을 찾을 수 없어요. draftId=" + draftId));
    }
}
