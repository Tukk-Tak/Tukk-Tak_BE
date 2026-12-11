package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.ai;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftBusyException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini")
public class GeminiAiDraftGenerator implements GenerateAiDraftPort {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta";
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final AiDraftPromptBuilder promptBuilder;
    private final RestClient restClient;
    private final String model;
    private final MeterRegistry meterRegistry;

    public GeminiAiDraftGenerator(
            AiDraftPromptBuilder promptBuilder,
            @Value("${ai.api-key}") String apiKey,
            @Value("${ai.model}") String model,
            @Value("${ai.timeout}") Duration timeout,
            MeterRegistry meterRegistry
    ) {
        this.promptBuilder = promptBuilder;
        this.model = model;
        this.meterRegistry = meterRegistry;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);

        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("x-goog-api-key", apiKey)
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public GeneratedAiDraft generate(Map<String, Object> input) {
        long start = System.nanoTime();
        Map<String, Object> response = null;
        String result = "FAIL";
        Throwable error = null;

        try {
            response = restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildRequest(input))
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            GeneratedAiDraft draft = AiDraftPostProcessor.process(parse(extractText(response)), input);
            result = "OK";
            return draft;

        } catch (AiDraftGenerationException e) {
            error = e;
            throw e;
        } catch (RestClientResponseException e) {
            error = e;
            log.warn("Gemini 호출에 실패했어요. status={}", e.getStatusCode().value());
            int status = e.getStatusCode().value();
            if (status == 429 || status == 503) {
                throw new AiDraftBusyException("AI 요청이 몰려 있어요.");
            }
            throw new AiDraftGenerationException("AI 호출에 실패했어요.");
        } catch (Exception e) {
            error = e;
            log.warn("Gemini 호출 또는 응답 처리에 실패했어요.", e);
            throw new AiDraftGenerationException("AI 호출에 실패했어요.");
        } finally {
            logCall(result, start, response, error);
        }
    }

    private Map<String, Object> buildRequest(Map<String, Object> input) {
        return Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", promptBuilder.system()))),
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", promptBuilder.user(input))))),
                "generationConfig", Map.of("responseMimeType", "application/json")
        );
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<String, Object> response) {
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new AiDraftGenerationException("AI 응답에 결과가 없어요.");
        }

        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = content == null ? null : (List<Map<String, Object>>) content.get("parts");
        if (parts == null || parts.isEmpty()) {
            throw new AiDraftGenerationException("AI 응답에 본문이 없어요.");
        }

        StringBuilder text = new StringBuilder();
        for (Map<String, Object> part : parts) {
            Object value = part.get("text");
            if (value != null) {
                text.append(value);
            }
        }
        return text.toString();
    }

    @SuppressWarnings("unchecked")
    private GeneratedAiDraft parse(String json) {
        Map<String, Object> root = MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
        return new GeneratedAiDraft(
                (Map<String, Object>) root.get("theme"),
                (List<Map<String, Object>>) root.get("rows"));
    }

    // 호출 1건당 한 줄. 실패한 호출도 토큰이 나가서 같이 남긴다
    private void logCall(String result, long startNanos, Map<String, Object> response, Throwable error) {
        long latencyMs = (System.nanoTime() - startNanos) / 1_000_000;
        Map<String, Object> usage = response == null ? null : asMap(response.get("usageMetadata"));
        recordMetrics(result, latencyMs, usage, error);

        log.info("[AI_METRIC] result={} latencyMs={} model={} promptTokens={} outputTokens={} thoughtTokens={} finishReason={} error={}",
                result, latencyMs, model,
                number(usage, "promptTokenCount"),
                number(usage, "candidatesTokenCount"),
                thoughtTokens(usage),
                finishReason(response),
                errorLabel(error));
    }

    // 대시보드용 지표: 호출 횟수와 응답 시간, 토큰 수
    private void recordMetrics(String result, long latencyMs, Map<String, Object> usage, Throwable error) {
        Timer.builder("ai.draft.call")
                .tag("model", model)
                .tag("result", result)
                .tag("error", errorLabel(error))
                .publishPercentileHistogram()
                .maximumExpectedValue(Duration.ofMinutes(3))
                .register(meterRegistry)
                .record(latencyMs, TimeUnit.MILLISECONDS);

        countTokens("prompt", number(usage, "promptTokenCount"));
        countTokens("output", number(usage, "candidatesTokenCount"));
        countTokens("thought", thoughtTokens(usage));
    }

    private void countTokens(String type, Object value) {
        if (value instanceof Number tokens) {
            meterRegistry.counter("ai.draft.tokens", "model", model, "type", type)
                    .increment(tokens.doubleValue());
        }
    }

    private String errorLabel(Throwable error) {
        if (error == null) {
            return "-";
        }
        if (error instanceof RestClientResponseException http) {
            return "HTTP_" + http.getStatusCode().value();
        }
        if (error instanceof ResourceAccessException) {
            return "TIMEOUT_OR_IO";
        }
        return error.getClass().getSimpleName();
    }

    private String finishReason(Map<String, Object> response) {
        if (response == null || !(response.get("candidates") instanceof List<?> candidates) || candidates.isEmpty()
                || !(candidates.get(0) instanceof Map<?, ?> first)) {
            return "-";
        }
        Object reason = first.get("finishReason");
        return reason == null ? "-" : reason.toString();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        return value instanceof Map<?, ?> map ? (Map<String, Object>) map : null;
    }

    private Object number(Map<String, Object> usage, String key) {
        return usage == null || usage.get(key) == null ? "-" : usage.get(key);
    }

    // 사고 토큰 = 전체 - 입력 - 출력
    private Object thoughtTokens(Map<String, Object> usage) {
        if (usage == null || !(usage.get("totalTokenCount") instanceof Number total)
                || !(usage.get("promptTokenCount") instanceof Number prompt)
                || !(usage.get("candidatesTokenCount") instanceof Number output)) {
            return "-";
        }
        return total.longValue() - prompt.longValue() - output.longValue();
    }
}
