package com.ohgiraffer.tukk_tak.tukk_tak.site.application.port;

import java.util.List;
import java.util.Map;

public interface GenerateAiDraftPort {

    // 초안 생성
    // 호출 실패, 시간 초과, 응답을 읽지 못한 경우는 예외
    GeneratedAiDraft generate(Map<String, Object> input);

    record GeneratedAiDraft(
            Map<String, Object> theme,
            List<Map<String, Object>> rows
    ) {}
}
