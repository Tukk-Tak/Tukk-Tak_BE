package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;


import com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy.AiDraftPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort.GeneratedAiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftGenerateUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyProcessedException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/*
 * comment.
 *  AI 초안 생성 (백그라운드)
 *  AI 호출이 오래 걸려서 @Transactional을 걸지 않는다. (DB 커넥션을 오래 잡지 않으려고)
 *  DB 작업은 AiDraftResultProcessor의 트랜잭션에서 처리
 *  어떤 경우에도 예외를 밖으로 던지지 않는다.
 * */

@Slf4j
@Service
@RequiredArgsConstructor
public class AiDraftGenerateService implements AiDraftGenerateUsecase {

    private static final String FAIL_REASON = "AI 초안 생성에 실패했어요.";

    private final AiDraftRepository aiDraftRepository;
    private final GenerateAiDraftPort generateAiDraftPort;
    private final AiDraftPolicy aiDraftPolicy;
    private final AiDraftResultProcessor aiDraftResultProcessor;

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
            aiDraftResultProcessor.complete(draftId, generated.theme(), generated.rows());

        } catch (AiDraftAlreadyProcessedException e) {
            // 이미 실패 처리된 초안(stale 정리 등)에 늦게 도착한 결과는 버린다
            log.info("이미 처리된 AI 초안이라 결과를 버려요. draftId={}", draftId);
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

    // 실패 처리도 실패하면 PENDING으로 남겨두고, 나중에 stale 정리가 처리
    private void fail(Long draftId) {
        try {
            aiDraftResultProcessor.fail(draftId, FAIL_REASON);
        } catch (AiDraftAlreadyProcessedException e) {
            log.info("이미 처리된 AI 초안이에요. draftId={}", draftId);
        } catch (Exception e) {
            log.error("AI 초안 실패 처리에도 실패했어요. draftId={}", draftId, e);
        }
    }
}