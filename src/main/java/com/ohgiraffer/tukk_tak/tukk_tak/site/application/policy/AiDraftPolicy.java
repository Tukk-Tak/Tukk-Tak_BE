package com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.command.CreateAiDraftCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteRowsValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteThemeValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyGeneratingException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftGenerationException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftLimitExceededException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.InvalidAiDraftInputException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Industry;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class AiDraftPolicy {

    private static final int MAX_HIGHLIGHT_COUNT = 3;
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private final SiteThemeValidator siteThemeValidator;
    private final SiteRowsValidator siteRowsValidator;

    // 이미 만들고 있는 초안이 있으면 막음
    public void validateNotGenerating(boolean existsPending) {
        if (existsPending) {
            throw new AiDraftAlreadyGeneratingException("이미 AI 초안을 만들고 있어요. 완료된 뒤에 다시 시도해 주세요.");
        }
    }

    // 사용 횟수를 올리지 못했으면 한도를 넘은 것
    public void validateUsageIncreased(boolean increased, PlanName plan) {
        if (!increased) {
            int limit = PlanLimits.of(plan).aiUsageLimit();
            String message = (plan == PlanName.FREE)
                    ? "무료 플랜은 AI 초안을 " + limit + "회만 만들 수 있어요."
                    : "이번 달 AI 초안은 최대 " + limit + "회까지 만들 수 있어요.";
            throw new AiDraftLimitExceededException(message);
        }
    }

    // 항목끼리 맞물려야 하는 입력값 검사 (필수값, 길이는 요청 DTO의 어노테이션에서 처리)
    public void validateInput(CreateAiDraftCommand command) {
        if (command.industry() == Industry.CUSTOM && isBlank(command.industryCustom())) {
            throw new InvalidAiDraftInputException("업종을 직접 입력해 주세요.");
        }

        if (command.colors().stream().anyMatch(c -> c == null || !HEX_COLOR.matcher(c).matches())) {
            throw new InvalidAiDraftInputException("색상 형식이 올바르지 않아요.");
        }

        if (countHighlights(command) > MAX_HIGHLIGHT_COUNT) {
            throw new InvalidAiDraftInputException("강조 특징은 직접 입력을 포함해 최대 " + MAX_HIGHLIGHT_COUNT + "개까지 고를 수 있어요.");
        }

        if (hasDuplicate(command.moodKeywords()) || hasDuplicate(command.colors())
                || hasDuplicate(command.footerItems()) || hasDuplicate(command.highlights())
                || hasDuplicate(command.customHighlights())) {
            throw new InvalidAiDraftInputException("중복된 항목이 있어요.");
        }
    }

    // AI가 만든 결과가 쓸 수 있는 모양인지 검사
    public void validateGenerated(Map<String, Object> theme, List<Map<String, Object>> rows) {
        String themeError = siteThemeValidator.findError(theme);
        if (themeError != null) {
            throw new AiDraftGenerationException("AI 응답 테마가 올바르지 않아요. " + themeError);
        }
        String rowsError = siteRowsValidator.findGeneratedError(rows);
        if (rowsError != null) {
            throw new AiDraftGenerationException("AI 응답 본문이 올바르지 않아요. " + rowsError);
        }
    }

    private int countHighlights(CreateAiDraftCommand command) {
        int selected = command.highlights() == null ? 0 : command.highlights().size();
        int custom = command.customHighlights() == null ? 0
                : (int) command.customHighlights().stream().filter(s -> !isBlank(s)).count();
        return selected + custom;
    }

    private boolean hasDuplicate(List<?> items) {
        return items != null && new HashSet<>(items).size() != items.size();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
