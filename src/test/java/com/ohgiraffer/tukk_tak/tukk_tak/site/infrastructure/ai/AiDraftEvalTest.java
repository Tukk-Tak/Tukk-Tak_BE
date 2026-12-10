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

    @Autowired
    private AiDraftPromptBuilder promptBuilder;

    @Test
    void 평가_입력으로_초안을_생성한다() throws Exception {
        GeminiAiDraftGenerator generator = new GeminiAiDraftGenerator(
                promptBuilder,
                System.getenv("AI_API_KEY"),
                "gemini-3.5-flash-lite",
                Duration.ofMinutes(2));

        List<Map<String, Object>> inputs;
        try (InputStream stream = getClass().getResourceAsStream("/ai/eval-inputs.json")) {
            inputs = MAPPER.readValue(stream, new TypeReference<List<Map<String, Object>>>() {});
        }

        Path outputDir = Files.createDirectories(Path.of("build/ai-eval"));

        SiteThemeValidator themeValidator = new SiteThemeValidator();
        SiteRowsValidator rowsValidator = new SiteRowsValidator();
        int passed = 0;

        for (int i = 0; i < inputs.size(); i++) {
            Map<String, Object> input = inputs.get(i);
            String name = (i + 1) + "_" + input.get("storeName");

            try {
                GeneratedAiDraft draft = generator.generate(input);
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

            Thread.sleep(5000); // 분당 요청 한도 대비
        }

        System.out.println("첫 시도 통과: " + passed + "/" + inputs.size());
    }
}