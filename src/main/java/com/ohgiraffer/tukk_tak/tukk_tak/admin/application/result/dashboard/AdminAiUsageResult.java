package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsageUnit;

import java.time.LocalDate;
import java.util.List;

/*
 * comment.
 *  관리자 AI 사용 횟수 그래프 결과 (한 구간)
 * */

public record AdminAiUsageResult(
        AdminAiUsageUnit unit,      // DAILY 또는 MONTHLY
        String periodStart,         // 구간 시작 (일별은 yyyy-MM-dd, 월별은 yyyy-MM)
        String periodEnd,           // 구간 끝 (같은 형식)
        LocalDate baseDate,         // 조회한 날짜 (오늘)
        boolean hasPrevious,        // 이 구간보다 오래된 기록이 있는지 (이전 버튼)
        boolean hasNext,            // 더 최근 구간이 있는지 (다음 버튼)
        boolean empty,              // 구간 안의 값이 모두 0인지 (빈 상태 화면)
        List<Item> items            // 막대 하나씩 (일별 30개, 월별 12개)
) {
    // 막대 하나
    public record Item(
            String period,          // 날짜(일별 yyyy-MM-dd) 또는 달(월별 yyyy-MM)
            long count,             // 그 기간의 AI 사용 횟수
            Long change,            // 전일(전월) 대비 증감, 진행 중인 달은 null
            boolean current         // 오늘(일별) 또는 이번 달(월별)인지
    ) {
    }
}
