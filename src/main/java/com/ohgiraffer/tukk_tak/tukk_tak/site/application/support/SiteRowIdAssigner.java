package com.ohgiraffer.tukk_tak.tukk_tak.site.application.support;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/*
 *  AI가 만든 rows에 row, section, 목록 항목의 id를 서버가 채운다
 *  프론트 편집기가 블록을 구분하는 키라서 AI에게는 만들게 하지 않는다
 *  원본은 바꾸지 않고 id가 들어간 새 구조를 돌려주고 AI가 id를 넣어 보냈어도 덮어쓴다
 * */

@Component
public class SiteRowIdAssigner {

    public List<Map<String, Object>> assign(List<Map<String, Object>> rows) {
        return rows.stream().map(this::assignRow).toList();
    }

    private Map<String, Object> assignRow(Map<String, Object> row) {
        Map<String, Object> result = withId(row);
        result.put("sections", mapList(row.get("sections")).stream().map(this::assignSection).toList());
        return result;
    }

    private Map<String, Object> assignSection(Map<String, Object> section) {
        Map<String, Object> result = withId(section);

        Map<String, Object> content = asMap(section.get("content"));
        if ("list".equals(section.get("type")) && content != null) {
            Map<String, Object> newContent = new LinkedHashMap<>(content);
            newContent.put("items", mapList(content.get("items")).stream().map(this::withId).toList());
            result.put("content", newContent);
        }
        return result;
    }

    // id를 맨 앞에 두고 나머지는 그대로 복사
    private Map<String, Object> withId(Map<String, Object> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", UUID.randomUUID().toString());
        source.forEach((key, value) -> {
            if (!"id".equals(key)) {
                result.put(key, value);
            }
        });
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        return value instanceof Map<?, ?> map ? (Map<String, Object>) map : null;
    }

    private List<Map<String, Object>> mapList(Object value) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object element : list) {
                Map<String, Object> map = asMap(element);
                if (map != null) {
                    result.add(map);
                }
            }
        }
        return result;
    }
}