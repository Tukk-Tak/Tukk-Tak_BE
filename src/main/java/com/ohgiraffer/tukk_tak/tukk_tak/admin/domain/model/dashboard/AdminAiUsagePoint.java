package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard;

import java.time.LocalDate;

/*
 * comment.
 *  하루치 AI 사용 횟수 (조회 전용 값, 기록이 있는 날만 존재한다)
 * */

public record AdminAiUsagePoint(
        LocalDate date,     // 사용한 날짜
        int count           // 그날의 AI 사용 횟수 (전체 회원 합계)
) {
}
