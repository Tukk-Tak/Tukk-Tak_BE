package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.ai;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort.GeneratedAiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteRowsValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteThemeValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// 실제 Gemini를 호출하므로 AI_EVAL=true일 때만 실행
@EnabledIfEnvironmentVariable(named = "AI_EVAL", matches = "true")
@SpringJUnitConfig(AiDraftPromptBuilder.class)
class AiDraftEvalTest {

    // 테스트 클래스에 환경변수로 AI_EVAL=true랑 AI_API_KEY 넣어야 테스트 가능

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final int MAX_ATTEMPTS = 3;

    String model = "gemini-3.8-flash";

    @Autowired
    private AiDraftPromptBuilder promptBuilder;

    @Test
    void 평가_입력으로_초안을_생성한다() throws Exception {

        GeminiAiDraftGenerator generator = new GeminiAiDraftGenerator(
                promptBuilder,
                System.getenv("AI_API_KEY"),
                model,
                Duration.ofMinutes(2),
        new io.micrometer.core.instrument.simple.SimpleMeterRegistry());

        List<Map<String, Object>> inputs;
        try (InputStream stream = getClass().getResourceAsStream("/ai/eval-inputs.json")) {
            inputs = MAPPER.readValue(stream, new TypeReference<List<Map<String, Object>>>() {});
        }

        Path outputDir = Files.createDirectories(Path.of("build/ai-eval-" + model));

        SiteThemeValidator themeValidator = new SiteThemeValidator();
        SiteRowsValidator rowsValidator = new SiteRowsValidator();
        int passed = 0;

        for (int i = 0; i < inputs.size(); i++) {
            Map<String, Object> input = inputs.get(i);
            String name = (i + 1) + "_" + input.get("storeName");

            // 결과 파일이 있으면 다시 호출하지 않음
            if (Files.exists(outputDir.resolve(name + ".json"))) {
                System.out.println("건너뜀: " + name);
                continue;
            }

            try {
                GeneratedAiDraft draft = generateWithRetry(generator, input, name);
                Files.writeString(outputDir.resolve(name + ".json"),
                        MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(draft));

                String error = themeValidator.findError(draft.theme());
                if (error == null) {
                    error = rowsValidator.findGeneratedError(draft.rows());
                }

                if (error == null) {
                    passed++;
                    System.out.println("통과: " + name);
                } else {
                    System.out.println("검증 실패: " + name + " - " + error);
                }
            } catch (Exception e) {
                System.out.println("호출 실패: " + name + " - " + e.getMessage());
            }

            Thread.sleep(15000); // 분당 요청 한도 대비
        }

        System.out.println("이번 실행 통과: " + passed);
    }

    // 실패하면 30초 뒤 다시 시도
    private GeneratedAiDraft generateWithRetry(GeminiAiDraftGenerator generator,
                                               Map<String, Object> input,
                                               String name) throws InterruptedException {
        for (int attempt = 1; ; attempt++) {
            try {
                return generator.generate(input);
            } catch (Exception e) {
                if (attempt == MAX_ATTEMPTS) {
                    throw e;
                }
                System.out.println("재시도 " + attempt + ": " + name);
                Thread.sleep(30000);
            }
        }
    }
}