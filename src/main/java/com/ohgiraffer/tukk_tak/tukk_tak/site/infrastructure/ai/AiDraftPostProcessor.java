package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.ai;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GenerateAiDraftPort.GeneratedAiDraft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/*
 *  AI 응답을 서버에서 보정
 *  1. 배경에 묻히는 글자색을 진하게(어두운 배경이면 밝게) 바꾼다
 *  2. AI가 빠뜨린 사진 자리를 채운다
 * */
final class AiDraftPostProcessor {

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    // 글자색별 최소 명도 대비
    // 본문은 또렷하게, 포인트색은 색감이 남게
    private static final Map<String, Double> MIN_CONTRASTS = Map.of(
            "text", 7.0,
            "textMuted", 7.0,
            "primary", 4.5
    );
    private static final int STEPS = 20;

    private AiDraftPostProcessor() {
    }

    static GeneratedAiDraft process(GeneratedAiDraft draft, Map<String, Object> input) {
        if (!"NONE".equals(input.get("photoCount"))) {
            fillImages(draft.rows());
        }
        return new GeneratedAiDraft(fixColors(draft.theme()), draft.rows());
    }

    // 색 형식이 틀린 경우는 건드리지 않고 검증에서 걸러지게 둔다
    private static Map<String, Object> fixColors(Map<String, Object> theme) {
        if (theme == null || !isColor(theme.get("bg")) || !isColor(theme.get("surface"))) {
            return theme;
        }
        int[] bg = rgb((String) theme.get("bg"));
        int[] surface = rgb((String) theme.get("surface"));

        Map<String, Object> fixed = new LinkedHashMap<>(theme);
        MIN_CONTRASTS.forEach((key, min) -> {
            if (isColor(theme.get(key))) {
                fixed.put(key, readable((String) theme.get(key), bg, surface, min));
            }
        });
        return fixed;
    }

    // bg와 surface 둘 다에서 읽힐 때까지 검정 또는 흰색을 조금씩 섞는다
    // 목표에 못 미치면 원래 색을 포함해 가장 잘 읽히는 색을 쓴다
    private static String readable(String color, int[] bg, int[] surface, double min) {
        int[] black = {0, 0, 0};
        int[] white = {255, 255, 255};
        int[] target = worstContrast(black, bg, surface) > worstContrast(white, bg, surface) ? black : white;

        int[] original = rgb(color);
        int[] best = original;
        for (int step = 1; step <= STEPS && worstContrast(best, bg, surface) < min; step++) {
            int[] mixed = mix(original, target, (double) step / STEPS);
            if (worstContrast(mixed, bg, surface) > worstContrast(best, bg, surface)) {
                best = mixed;
            }
        }
        return String.format("#%02x%02x%02x", best[0], best[1], best[2]);
    }

    // bg와 surface 중 더 안 읽히는 쪽의 대비
    private static double worstContrast(int[] color, int[] bg, int[] surface) {
        return Math.min(contrast(color, bg), contrast(color, surface));
    }

    private static void fillImages(List<Map<String, Object>> rows) {
        if (rows == null) {
            return;
        }
        for (Map<String, Object> row : rows) {
            if (row == null || !(row.get("sections") instanceof List<?> sections)) {
                continue;
            }
            for (Object section : sections) {
                fillImage(section);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void fillImage(Object section) {
        if (!(section instanceof Map<?, ?> map) || !(map.get("content") instanceof Map<?, ?> rawContent)) {
            return;
        }
        Map<String, Object> content = (Map<String, Object>) rawContent;
        String kind = map.get("type") + ":" + map.get("variant");

        switch (kind) {
            case "hero:split", "hero:fullImage", "text:withImage" -> putEmptyImage(content);
            case "list:card", "list:row", "list:zigzag" -> {
                if (content.get("items") instanceof List<?> items) {
                    for (Object item : items) {
                        if (item instanceof Map<?, ?> itemMap) {
                            putEmptyImage((Map<String, Object>) itemMap);
                        }
                    }
                }
            }
            default -> { }
        }
    }

    private static void putEmptyImage(Map<String, Object> target) {
        target.putIfAbsent("image", Map.of("url", ""));
    }

    private static boolean isColor(Object value) {
        return value instanceof String color && HEX_COLOR.matcher(color).matches();
    }

    private static int[] rgb(String hex) {
        return new int[]{
                Integer.parseInt(hex.substring(1, 3), 16),
                Integer.parseInt(hex.substring(3, 5), 16),
                Integer.parseInt(hex.substring(5, 7), 16)
        };
    }

    private static int[] mix(int[] from, int[] to, double ratio) {
        int[] result = new int[3];
        for (int i = 0; i < 3; i++) {
            result[i] = (int) Math.round(from[i] + (to[i] - from[i]) * ratio);
        }
        return result;
    }

    // WCAG 명도 대비 (1 ~ 21)
    private static double contrast(int[] a, int[] b) {
        double first = luminance(a);
        double second = luminance(b);
        return (Math.max(first, second) + 0.05) / (Math.min(first, second) + 0.05);
    }

    private static double luminance(int[] rgb) {
        return 0.2126 * channel(rgb[0]) + 0.7152 * channel(rgb[1]) + 0.0722 * channel(rgb[2]);
    }

    private static double channel(int value) {
        double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}