package com.ohgiraffer.tukk_tak.tukk_tak.site.application.support;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 *  theme 값이 규칙(키 8개, 색 형식, 둥글기 범위, 글꼴 id)에 맞는지 검사
 *  AI 초안 결과 검증과 사이트 저장 요청 검증에서 같이 사용
 * */

@Component
public class SiteThemeValidator {

    private static final Set<String> COLOR_KEYS = Set.of("bg", "surface", "text", "textMuted", "border", "primary");
    private static final Set<String> KEYS = Set.of("bg", "surface", "text", "textMuted", "border", "primary", "radius", "font");
    private static final Set<String> FONTS = Set.of("noto-sans", "noto-serif", "gowun-dodum", "gaegu", "jua", "do-hyeon");
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private static final Pattern RADIUS = Pattern.compile("^(\\d{1,2})px$");
    private static final int MAX_RADIUS = 24;

    // 문제가 없으면 null, 있으면 사유를 돌려준다
    public String findError(Map<String, Object> theme) {
        if (theme == null || theme.isEmpty()) {
            return "테마가 없어요.";
        }
        if (!theme.keySet().equals(KEYS)) {
            return "테마 키가 올바르지 않아요.";
        }

        for (String key : COLOR_KEYS) {
            if (!(theme.get(key) instanceof String color) || !HEX_COLOR.matcher(color).matches()) {
                return "테마 색상 형식이 올바르지 않아요. (" + key + ")";
            }
        }

        if (!(theme.get("radius") instanceof String radius)) {
            return "테마 둥글기 형식이 올바르지 않아요.";
        }
        Matcher matcher = RADIUS.matcher(radius);
        if (!matcher.matches() || Integer.parseInt(matcher.group(1)) > MAX_RADIUS) {
            return "테마 둥글기는 0px부터 " + MAX_RADIUS + "px까지만 쓸 수 있어요.";
        }

        if (!(theme.get("font") instanceof String font) || !FONTS.contains(font)) {
            return "테마 글꼴이 올바르지 않아요.";
        }

        return null;
    }
}
