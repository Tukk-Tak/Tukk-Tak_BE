package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.ai;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.FooterItem;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Highlight;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Industry;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.MenuCount;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.MoodKeyword;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.PhotoCount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class AiDraftPromptBuilder {

    private static final String INTRO = """
            너는 소상공인 홈페이지 초안을 만드는 디자이너 겸 카피라이터다.
            입력된 매장 정보와 아래 규칙에 맞춰 사이트의 theme와 rows를 만든다.
            AI가 쓴 티가 나지 않게, 업종과 분위기에 어울리는 구체적이고 자연스러운 한국어 문구를 쓴다.
            뻔한 홍보 문구와 같은 구조의 반복은 피한다.
            """;

    private final String system;
    private final List<String> moodLines;

    public AiDraftPromptBuilder(
            @Value("classpath:ai/guide/theme.md") Resource theme,
            @Value("classpath:ai/guide/blocks.md") Resource blocks,
            @Value("classpath:ai/guide/mood.md") Resource mood
    ) {
        this.system = INTRO + "\n" + read(theme) + "\n" + read(blocks);
        this.moodLines = read(mood).lines().toList();
    }

    public String system() {
        return system;
    }

    public String user(Map<String, Object> input) {
        List<MoodKeyword> moods = enums(input.get("moodKeywords"), MoodKeyword.class);
        List<FooterItem> footerItems = enums(input.get("footerItems"), FooterItem.class);
        List<Highlight> highlights = enums(input.get("highlights"), Highlight.class);
        Industry industry = Industry.valueOf((String) input.get("industry"));
        MenuCount menuCount = MenuCount.valueOf((String) input.get("menuCount"));
        PhotoCount photoCount = PhotoCount.valueOf((String) input.get("photoCount"));

        StringBuilder sb = new StringBuilder();
        sb.append("## 분위기 가이드\n").append(moodGuide(moods)).append("\n");
        sb.append("## 매장 정보\n");
        line(sb, "상호명", input.get("storeName"));
        line(sb, "업종", industry == Industry.CUSTOM ? input.get("industryCustom") : industry.getLabel());
        line(sb, "위치", input.get("location"));
        line(sb, "분위기 키워드(먼저 고른 순서)", moods.stream()
                .map(m -> m.getLabel() + "(" + m.name() + ")")
                .collect(Collectors.joining(", ")));
        line(sb, "사용자가 고른 색", String.join(", ", strings(input.get("colors"))));
        line(sb, "분위기 보완 설명", input.get("moodDescription"));
        line(sb, "메뉴 개수", menuCount.name() + " (" + menuCount.getLabel() + ")");
        line(sb, "사진 수", photoCount.name() + " (" + photoCount.getLabel() + ")");
        line(sb, "푸터에 표시할 항목", footerItems.stream()
                .map(FooterItem::getLabel)
                .collect(Collectors.joining(", ")));
        footerLine(sb, "영업시간", footerItems.contains(FooterItem.HOURS), input.get("businessHours"));
        footerLine(sb, "매장 전화번호", footerItems.contains(FooterItem.PHONE), input.get("businessPhone"));
        footerLine(sb, "주소", footerItems.contains(FooterItem.ADDRESS), input.get("address"));
        line(sb, "강조 특징", highlightText(highlights, strings(input.get("customHighlights"))));        sb.append("\n위 규칙대로 JSON 하나만 응답해.");
        return sb.toString();
    }

    private void footerLine(StringBuilder sb, String name, boolean on, Object value) {
        if (!on) {
            return;
        }
        String text = (value == null || value.toString().isBlank()) ? "(입력 없음)" : value.toString();
        sb.append("- ").append(name).append(": ").append(text).append('\n');
    }

    // 표의 키워드 행 중 선택된 것만 남기고 나머지는 그대로
    private String moodGuide(List<MoodKeyword> selected) {
        StringBuilder sb = new StringBuilder();
        for (String line : moodLines) {
            if (isMoodRow(line) && selected.stream().noneMatch(m -> line.startsWith("| " + m.name() + " "))) {
                continue;
            }
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private boolean isMoodRow(String line) {
        return Arrays.stream(MoodKeyword.values()).anyMatch(m -> line.startsWith("| " + m.name() + " "));
    }

    private String highlightText(List<Highlight> highlights, List<String> customs) {
        List<String> all = highlights.stream().map(Highlight::getLabel).collect(Collectors.toList());
        customs.stream().filter(s -> !s.isBlank()).forEach(all::add);
        return String.join(", ", all);
    }

    private void line(StringBuilder sb, String name, Object value) {
        if (value == null || value.toString().isBlank()) {
            return;
        }
        sb.append("- ").append(name).append(": ").append(value).append('\n');
    }

    private List<String> strings(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().map(String::valueOf).toList();
    }

    private <E extends Enum<E>> List<E> enums(Object value, Class<E> type) {
        return strings(value).stream().map(v -> Enum.valueOf(type, v)).toList();
    }

    private String read(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("AI 가이드 파일을 읽지 못했어요: " + resource.getFilename(), e);
        }
    }
}
