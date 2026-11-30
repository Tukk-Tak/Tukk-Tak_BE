package com.ohgiraffer.tukk_tak.tukk_tak.site.application.support;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class SiteRowsValidator {

    private static final Map<String, Set<String>> VARIANTS = Map.of(
            "header", Set.of("horizontal", "centered"),
            "hero", Set.of("fullImage", "split", "textOnly"),
            "text", Set.of("single", "withImage"),
            "list", Set.of("card", "row", "compact", "zigzag"),
            "gallery", Set.of("grid", "featured", "single"),
            "footer", Set.of("simple", "info")
    );

    // 반폭에 들어갈 수 있는 "type:variant"
    private static final Set<String> HALF_WIDTH_ALLOWED = Set.of(
            "text:single",
            "list:card", "list:row", "list:compact",
            "gallery:grid", "gallery:featured", "gallery:single"
    );

    private static final int MAX_BADGES = 5;

    /** 올바르면 null, 아니면 이유를 돌려줘요. */
    public String findError(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return "본문이 없어요.";
        }

        int headerCount = 0;
        int footerCount = 0;
        int heroCount = 0;
        int lastIndex = rows.size() - 1;

        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            if (row == null || !(row.get("sections") instanceof List<?> sections) || sections.isEmpty()) {
                return "비어 있는 행이 있어요.";
            }
            if (sections.size() > 2) {
                return "한 행에는 섹션을 최대 2개까지만 둘 수 있어요.";
            }

            for (Object element : sections) {
                if (!(element instanceof Map<?, ?> section)) {
                    return "섹션 형식이 올바르지 않아요.";
                }

                Object type = section.get("type");
                Object variant = section.get("variant");
                if (!(type instanceof String typeName) || !VARIANTS.containsKey(typeName)) {
                    return "알 수 없는 섹션 종류가 있어요.";
                }
                if (!(variant instanceof String variantName) || !VARIANTS.get(typeName).contains(variantName)) {
                    return "섹션 구조(variant)가 올바르지 않아요. (" + typeName + ")";
                }

                if (sections.size() == 2 && !HALF_WIDTH_ALLOWED.contains(typeName + ":" + variantName)) {
                    return "한 행에 2개를 둘 수 없는 구조예요. (" + typeName + ":" + variantName + ")";
                }

                switch (typeName) {
                    case "header" -> {
                        headerCount++;
                        if (i != 0) {
                            return "헤더는 맨 위 행에만 둘 수 있어요.";
                        }
                    }
                    case "footer" -> {
                        footerCount++;
                        if (i != lastIndex) {
                            return "푸터는 맨 아래 행에만 둘 수 있어요.";
                        }
                    }
                    case "hero" -> heroCount++;
                    default -> { }
                }

                String contentError = findContentError(typeName, section.get("content"));
                if (contentError != null) {
                    return contentError;
                }
            }
        }

        if (headerCount > 1) {
            return "헤더는 1개까지만 쓸 수 있어요.";
        }
        if (footerCount > 1) {
            return "푸터는 1개까지만 쓸 수 있어요.";
        }
        if (heroCount > 1) {
            return "히어로는 1개까지만 쓸 수 있어요.";
        }
        return null;
    }

    private String findContentError(String type, Object rawContent) {
        if (!(rawContent instanceof Map<?, ?> content)) {
            return "섹션 내용이 없어요. (" + type + ")";
        }

        switch (type) {
            case "header", "footer" -> {
                if (isBlank(content.get("brandName"))) {
                    return "상호명이 없어요. (" + type + ")";
                }
            }
            case "hero" -> {
                if (isBlank(content.get("title"))) {
                    return "히어로 제목이 없어요.";
                }
                if (content.get("badges") instanceof List<?> badges && badges.size() > MAX_BADGES) {
                    return "뱃지는 " + MAX_BADGES + "개까지만 쓸 수 있어요.";
                }
            }
            case "text" -> {
                if (isBlank(content.get("body"))) {
                    return "줄글 본문이 없어요.";
                }
            }
            case "list" -> {
                if (!(content.get("items") instanceof List<?> items) || items.isEmpty()) {
                    return "목록 항목이 없어요.";
                }
                for (Object item : items) {
                    if (!(item instanceof Map<?, ?> itemMap) || isBlank(itemMap.get("name"))) {
                        return "이름이 없는 목록 항목이 있어요.";
                    }
                }
            }
            case "gallery" -> {
                if (!(content.get("images") instanceof List<?> images) || images.isEmpty()) {
                    return "갤러리 사진이 없어요.";
                }
            }
            default -> { }
        }
        return null;
    }

    private boolean isBlank(Object value) {
        return !(value instanceof String text) || text.isBlank();
    }
}