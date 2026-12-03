package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminAiUsageResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsageUnit;

import java.util.List;

/*
 * comment.
 *  관리자 AI 사용 횟수 그래프 응답 (한 구간)
 * */

public record AdminAiUsageResponse(
        AdminAiUsageUnit unit,      // DAILY 또는 MONTHLY
        String periodStart,         // 구간 시작 (일별 yyyy-MM-dd, 월별 yyyy-MM)
        String periodEnd,           // 구간 끝 (같은 형식)
        String baseDate,            // 조회한 날짜 (진행 중인 달의 "N일 기준"에 쓴다)
        boolean hasPrevious,        // 이전 구간이 있는지
        boolean hasNext,            // 다음(더 최근) 구간이 있는지
        boolean empty,              // 구간 안의 값이 모두 0인지
        List<AdminAiUsageItem> items
) {
    public static AdminAiUsageResponse from(AdminAiUsageResult result) {
        return new AdminAiUsageResponse(result.unit(), result.periodStart(), result.periodEnd(),
                result.baseDate().toString(), result.hasPrevious(), result.hasNext(), result.empty(),
                result.items().stream().map(AdminAiUsageItem::from).toList());
    }

    // 막대 하나
    public record AdminAiUsageItem(
            String period,          // 날짜(일별) 또는 달(월별)
            long count,             // AI 사용 횟수
            Long change,            // 전일(전월) 대비 증감, 진행 중인 달은 null
            boolean current         // 오늘(일별) 또는 이번 달(월별)
    ) {

        public static AdminAiUsageItem from(AdminAiUsageResult.Item item) {
            return new AdminAiUsageItem(item.period(), item.count(), item.change(), item.current());
        }

    }
}
