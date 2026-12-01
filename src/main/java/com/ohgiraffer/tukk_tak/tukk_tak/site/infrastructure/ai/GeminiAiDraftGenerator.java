package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.ai;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini")
public class GeminiAiDraftGenerator implements GenerateAiDraftPort {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta";
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final AiDraftPromptBuilder promptBuilder;
    private final RestClient restClient;
    private final String model;

    public GeminiAiDraftGenerator(
            AiDraftPromptBuilder promptBuilder,
            @Value("${ai.api-key}") String apiKey,
            @Value("${ai.model}") String model,
            @Value("${ai.timeout}") Duration timeout
    ) {
        this.promptBuilder = promptBuilder;
        this.model = model;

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
        try {
            Map<String, Object> response = restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildRequest(input))
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            return parse(extractText(response));

        } catch (AiDraftGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Gemini 호출 또는 응답 처리에 실패했어요.", e);
            throw new AiDraftGenerationException("AI 호출에 실패했어요.");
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
}
