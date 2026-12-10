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
            입력된 매장 정보와 아래 규칙에 맞춰 사이트의 concept, theme, rows를 만든다.
            AI가 쓴 티가 나지 않게, 업종과 분위기에 어울리는 구체적이고 자연스러운 한국어 문구를 쓴다.
            뻔한 홍보 문구와 같은 구조의 반복은 피한다.
            """;

    // 사이트 흐름: 사진 먼저, 메뉴 먼저, 이야기 먼저, 나란히
    private enum Flow {
        PHOTO, MENU, STORY, SIDE
    }

    // 배경 톤
    private enum Tone {
        WHITE("깨끗한 흰색이나 아주 연한 회색 배경"),
        CREAM("아주 연하게 누런 기만 도는 아이보리 배경과 흰색에 가까운 surface"),
        PASTEL("아주 연한 파스텔 배경(분홍, 살구, 민트, 하늘 중 하나)과 흰색 surface"),
        GREEN("색이 확실히 느껴지는 연녹색·올리브 계열 배경. 흰색에 가까우면 안 된다"),
        VIVID("아주 연한 버터색 배경(#fff7df 정도)과 흰색 surface. 선명한 주황·빨강은 배경에 쓰지 말고 primary에만 쓴다"),
        DEEP("진한 갈색·버건디·짙은 녹색 배경에 밝은 글자색"),
        DARK("검정에 가까운 어두운 배경에 밝은 글자색");

        private final String guide;

        Tone(String guide) {
            this.guide = guide;
        }
    }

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
        line(sb, "강조 특징", highlightText(highlights, strings(input.get("customHighlights"))));

        boolean hasPhoto = photoCount != PhotoCount.NONE;
        Flow flow = flow(industry, moods.get(0), input.get("moodDescription"), menuCount, hasPhoto);

        // 배경색
        Tone tone = tone(industry, moods.get(0), input.get("moodDescription"));
        sb.append("\n## 이번 사이트의 구성 (반드시 이대로)\n");
        line(sb, "header와 footer 사이 순서", sections(flow, hasPhoto));
        line(sb, "list variant", listVariant(flow, menuCount, hasPhoto));

        // 배경색
        line(sb, "배경 톤", tone.guide
                + ". 분위기 가이드의 색 방향보다 우선한다. surface는 bg와 구분되게 하고, 사용자가 고른 색이 있으면 같은 계열을 반영한다");

        sb.append("\n위 규칙대로 JSON 하나만 응답해.");
        return sb.toString();
    }

    // 보완 설명 → 메뉴 개수 → 첫 번째 분위기 키워드 순으로 판단
    private Flow flow(Industry industry, MoodKeyword mood, Object description,
                      MenuCount menuCount, boolean hasPhoto) {
        String text = description == null ? "" : description.toString();

        Flow flow;
        if (containsAny(text, "안심", "건강", "전통", "년째", "대째")) {
            flow = Flow.STORY;
        } else if (containsAny(text, "귀여", "아기자기", "예쁜", "감성")) {
            flow = Flow.PHOTO;
        } else if (menuCount == MenuCount.FROM_16) {
            flow = Flow.MENU;
        } else {
            flow = switch (mood) {
                case TRADITIONAL, VINTAGE -> Flow.STORY;
                case MODERN, LUXURIOUS -> Flow.SIDE;
                case EMOTIONAL, TRENDY, NATURAL -> Flow.PHOTO;
                case LIVELY, CASUAL -> Flow.MENU;
                case COZY -> industry == Industry.SNACK || industry == Industry.PUB ? Flow.MENU : Flow.STORY;
            };
        }

        // 사진이 없으면 사진 중심 흐름은 쓸 수 없음
        if (!hasPhoto && flow == Flow.PHOTO) {
            return Flow.MENU;
        }
        if (!hasPhoto && flow == Flow.SIDE) {
            return Flow.STORY;
        }
        return flow;
    }

    // 보완 설명 → 업종 → 첫 번째 분위기 키워드 순으로 판단
    // 배경색
    private Tone tone(Industry industry, MoodKeyword mood, Object description) {
        String text = description == null ? "" : description.toString();

        if (containsAny(text, "귀여", "아기자기")) {
            return Tone.PASTEL;
        }
        if (industry == Industry.PUB) {
            return Tone.DARK;
        }
        return switch (mood) {
            case MODERN, CASUAL -> Tone.WHITE;
            case COZY, TRADITIONAL -> Tone.CREAM;
            case EMOTIONAL -> Tone.PASTEL;
            case NATURAL -> Tone.GREEN;
            case LIVELY -> Tone.VIVID;
            case VINTAGE -> Tone.DEEP;
            case LUXURIOUS, TRENDY -> Tone.DARK;
        };
    }

    private String sections(Flow flow, boolean hasPhoto) {
        return switch (flow) {
            case PHOTO -> "hero(fullImage) → gallery → list → text(single)";
            case MENU -> hasPhoto
                    ? "hero(split) → list → gallery → text(single)"
                    : "hero(textOnly) → list → text(single)";
            case STORY -> hasPhoto
                    ? "hero(split) → text(withImage) → list → gallery"
                    : "hero(textOnly) → text(single) → list";
            case SIDE -> "hero(split) → text(single)와 gallery를 한 줄에 함께 → list → text(single, 방문 안내)";
        };
    }

    private String listVariant(Flow flow, MenuCount menuCount, boolean hasPhoto) {
        return switch (menuCount) {
            case UP_TO_5 -> {
                if (flow == Flow.STORY && hasPhoto) {
                    yield "zigzag";
                }
                yield flow == Flow.SIDE ? "row" : "card";
            }
            case FROM_6_TO_15 -> flow == Flow.PHOTO ? "card" : "row";
            case FROM_16 -> "compact";
        };
    }

    private boolean containsAny(String text, String... words) {
        return Arrays.stream(words).anyMatch(text::contains);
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