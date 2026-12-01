package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;


import com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy.AiDraftPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort.GeneratedAiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteRowIdAssigner;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftGenerateUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyProcessedException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiDraftGenerateService implements AiDraftGenerateUsecase {

    // AI 초안 생성용 서비스

    private static final String FAIL_MESSAGE = "AI 초안 생성에 실패했어요.";

    private final AiDraftRepository aiDraftRepository;
    private final GenerateAiDraftPort generateAiDraftPort;
    private final AiDraftPolicy aiDraftPolicy;
    private final AiDraftResultProcessor aiDraftResultProcessor;
    private final SiteRowIdAssigner siteRowIdAssigner;

    @Value("${ai.max-attempts}")
    private int maxAttempts;

    @Override
    public void generateAiDraft(Long draftId) {
        try {
            AiDraft draft = aiDraftRepository.findById(draftId).orElse(null);
            if (draft == null || draft.getStatus() != AiDraftStatus.PENDING) {
                log.warn("처리할 AI 초안이 없거나 이미 끝났어요. draftId={}", draftId);
                return;
            }

            GeneratedAiDraft generated = generateWithRetry(draft.getInput());
            aiDraftResultProcessor.complete(
                    draftId, generated.theme(), siteRowIdAssigner.assign(generated.rows()));

        } catch (AiDraftAlreadyProcessedException e) {
            log.info("이미 처리된 AI 초안이라 결과를 버려요. draftId={}", draftId);
        } catch (OptimisticLockingFailureException e) {
            log.info("다른 처리가 먼저 끝나서 결과를 버려요. draftId={}", draftId);
        } catch (Exception e) {
            log.error("AI 초안 생성에 실패했어요. draftId={}", draftId, e);
            fail(draftId);
        }
    }

    // 호출 실패나 결과 검증 실패는 최대 횟수까지 다시 시도
    private GeneratedAiDraft generateWithRetry(Map<String, Object> input) {
        AiDraftGenerationException last = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                GeneratedAiDraft generated = generateAiDraftPort.generate(input);
                aiDraftPolicy.validateGenerated(generated.theme(), generated.rows());
                return generated;
            } catch (AiDraftGenerationException e) {
                last = e;
                log.warn("AI 초안 생성 시도 실패 ({}/{}): {}", attempt, maxAttempts, e.getMessage());
            }
        }
        throw last;
    }

    // 실패 처리도 실패하면 PENDING으로 남겨두고 나중에 stale 정리가 처리
    private void fail(Long draftId) {
        try {
            aiDraftResultProcessor.fail(draftId, FAIL_MESSAGE);
        } catch (AiDraftAlreadyProcessedException e) {
            log.info("이미 처리된 AI 초안이에요. draftId={}", draftId);
        } catch (Exception e) {
            log.error("AI 초안 실패 처리에도 실패했어요. draftId={}", draftId, e);
        }
    }
}