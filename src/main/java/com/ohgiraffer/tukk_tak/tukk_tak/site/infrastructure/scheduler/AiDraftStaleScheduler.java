package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.scheduler;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft.AiDraftResultProcessor;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyProcessedException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft.AiDraftDocument;
import com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft.SpringDataAiDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiDraftStaleScheduler {

    /* ai 초안 생성 요청 이후
    *  pending 상태로 5분이 넘어가면 실패처리하는 스케줄러 */

    private static final int BATCH_SIZE = 100;
    private static final String FAIL_MESSAGE  = "AI 초안 생성 시간이 초과됐어요. 사용 횟수는 차감되지 않아요.";

    private final SpringDataAiDraftRepository springDataAiDraftRepository;
    private final AiDraftResultProcessor aiDraftResultProcessor;

    @Value("${ai.pending-timeout}")
    private Duration pendingTimeout;

    // 1분마다 PENDING이 8분을 넘긴 초안을 FAILED 처리 (한 번에 최대 100개)
    @Scheduled(cron = "0 * * * * *", zone = "Asia/Seoul")
    public void failStaleDrafts() {
        List<AiDraftDocument> stale = springDataAiDraftRepository.findByStatusAndCreatedAtBeforeOrderById(
                AiDraftStatus.PENDING,
                LocalDateTime.now().minus(pendingTimeout),
                PageRequest.of(0, BATCH_SIZE));

        for (AiDraftDocument document : stale) {
            try {
                aiDraftResultProcessor.fail(document.getId(), FAIL_MESSAGE );
                log.info("오래된 PENDING AI 초안을 실패 처리했어요. draftId={}", document.getId());
            } catch (AiDraftAlreadyProcessedException e) {
                log.info("이미 처리된 AI 초안이에요. draftId={}", document.getId());
            } catch (OptimisticLockingFailureException e) {
                log.info("다른 처리가 먼저 끝났어요. draftId={}", document.getId());
            } catch (Exception e) {
                log.error("오래된 AI 초안 실패 처리에 실패했어요. draftId={}", document.getId(), e);
            }
        }
    }
}
