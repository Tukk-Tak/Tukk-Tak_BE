package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;


import com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy.AiDraftPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort.GeneratedAiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteRowIdAssigner;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftGenerateUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyProcessedException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftBusyException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiDraftGenerateService implements AiDraftGenerateUsecase {

    // AI 초안 생성용 서비스

    private final AiDraftRepository aiDraftRepository;
    private final GenerateAiDraftPort generateAiDraftPort;
    private final AiDraftPolicy aiDraftPolicy;
    private final AiDraftResultProcessor aiDraftResultProcessor;
    private final SiteRowIdAssigner siteRowIdAssigner;
    private final Executor taskExecutor;
    private final MeterRegistry meterRegistry;

    @Value("${ai.max-attempts}")
    private int maxAttempts;

    @Value("${ai.retry-delay}")
    private Duration retryDelay;

    @Override
    public void generateAiDraft(Long draftId) {
        try {
            AiDraft draft = aiDraftRepository.findById(draftId).orElse(null);
            if (draft == null || draft.getStatus() != AiDraftStatus.PENDING) {
                log.warn("처리할 AI 초안이 없거나 이미 끝났어요. draftId={}", draftId);
                return;
            }

            long queueWaitMs = Duration.between(draft.getCreatedAt(), LocalDateTime.now()).toMillis();
            String pool = poolSnapshot();

            GeneratedAiDraft generated = generateWithRetry(draftId, queueWaitMs, pool, draft.getInput());

            long saveStart = System.nanoTime();
            aiDraftResultProcessor.complete(
                    draftId, generated.theme(), siteRowIdAssigner.assign(generated.rows()));
            logSave(draftId, "COMPLETED", saveStart);

        } catch (AiDraftAlreadyProcessedException e) {
            log.info("이미 처리된 AI 초안이라 결과를 버려요. draftId={}", draftId);
        } catch (OptimisticLockingFailureException e) {
            log.info("다른 처리가 먼저 끝나서 결과를 버려요. draftId={}", draftId);
        } catch (AiDraftBusyException e) {
            log.warn("AI 요청이 몰려 초안 생성에 실패했어요. draftId={}", draftId);
            fail(draftId, "현재 AI 초안 생성 요청이 많아요. 잠시 후 다시 시도해 주세요. 사용 횟수는 차감되지 않았어요.");
        } catch (Exception e) {
            log.error("AI 초안 생성에 실패했어요. draftId={}", draftId, e);
            fail(draftId, "AI 초안을 만들지 못했어요. 사용 횟수는 차감되지 않았어요.");
        }
    }

    // 호출 실패나 결과 검증 실패는 최대 횟수까지 다시 시도
    private GeneratedAiDraft generateWithRetry(Long draftId, long queueWaitMs, String pool,
                                               Map<String, Object> input) {
        long start = System.nanoTime();
        AiDraftGenerationException last = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                GeneratedAiDraft generated = generateAiDraftPort.generate(input);
                aiDraftPolicy.validateGenerated(generated.theme(), generated.rows());
                logDraft(draftId, "OK", attempt, queueWaitMs, pool, start, "-");
                return generated;
            } catch (AiDraftGenerationException e) {
                last = e;
                log.warn("AI 초안 생성 시도 실패 ({}/{}): {}", attempt, maxAttempts, e.getMessage());

                // 요청이 몰린 경우만 기다렸다가 다시 시도
                if (e instanceof AiDraftBusyException && attempt < maxAttempts) {
                    waitBeforeRetry(attempt);
                }
            }
        }
        logDraft(draftId, "FAIL", maxAttempts, queueWaitMs, pool, start, last.getMessage());
        throw last;
    }

    // 시도할수록 더 오래 기다린다
    private void waitBeforeRetry(int attempt) {
        try {
            Thread.sleep(retryDelay.toMillis() * attempt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // 실패 처리도 실패하면 PENDING으로 남겨두고 나중에 stale 정리가 처리
    private void fail(Long draftId, String message) {
        try {
            long saveStart = System.nanoTime();
            aiDraftResultProcessor.fail(draftId, message);
            logSave(draftId, "FAILED", saveStart);
        } catch (AiDraftAlreadyProcessedException e) {
            log.info("이미 처리된 AI 초안이에요. draftId={}", draftId);
        } catch (Exception e) {
            log.error("AI 초안 실패 처리에도 실패했어요. draftId={}", draftId, e);
        }
    }

    // 초안 1건당 한 줄 (생성 단계): 대기 시간, 풀 상태, 재시도 횟수, AI 호출 + 검증 총 시간, 실패 이유
    private void logDraft(Long draftId, String result, int attempts, long queueWaitMs, String pool,
                          long startNanos, String reason) {
        long totalMs = (System.nanoTime() - startNanos) / 1_000_000;
        recordDraftMetrics(result, attempts, queueWaitMs, totalMs);
        log.info("[AI_METRIC] draft draftId={} result={} attempts={} queueWaitMs={} pool={} totalMs={} reason={}",
                draftId, result, attempts, queueWaitMs, pool, totalMs, reason);
    }

    // 결과 저장 단계: 저장, 횟수 환불, 알림까지 걸린 시간
    private void logSave(Long draftId, String result, long startNanos) {
        long saveMs = (System.nanoTime() - startNanos) / 1_000_000;
        log.info("[AI_METRIC] save draftId={} result={} saveMs={}", draftId, result, saveMs);
    }

    // 대시보드용 지표: 초안 1건 기준 성공/실패, 전체 소요 시간, 시도 횟수, 대기 시간
    private void recordDraftMetrics(String result, int attempts, long queueWaitMs, long totalMs) {
        Timer.builder("ai.draft.generate")
                .tag("result", result)
                .publishPercentileHistogram()
                .register(meterRegistry)
                .record(totalMs, TimeUnit.MILLISECONDS);

        meterRegistry.summary("ai.draft.attempts", "result", result).record(attempts);
        meterRegistry.timer("ai.draft.queue.wait").record(queueWaitMs, TimeUnit.MILLISECONDS);
    }

    // 생성이 시작되는 순간의 스레드풀 상태
    private String poolSnapshot() {
        if (taskExecutor instanceof ThreadPoolTaskExecutor pool) {
            return "active=" + pool.getActiveCount()
                    + ",queue=" + pool.getThreadPoolExecutor().getQueue().size();
        }
        return "-";
    }
}