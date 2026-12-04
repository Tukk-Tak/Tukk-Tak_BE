package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminAiUsageResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard.AdminAiUsageUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsagePoint;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsageUnit;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard.AdminAiUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  관리자 AI 사용 횟수 조회 서비스
 *  일별은 30일, 월별은 12개월을 한 구간으로 보고, page가 클수록 그만큼 과거 구간이다.
 *  기록이 없는 날은 0으로 채우고, 월별은 일별 기록을 자바에서 달마다 더한다. (읽는 행이 최대 396개)
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAiUsageService implements AdminAiUsageUsecase {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    // 일별 한 구간은 30일, 월별 한 구간은 12개월
    private static final int DAILY_DAYS = 30;
    private static final int MONTHLY_MONTHS = 12;

    private final AdminAiUsageRepository adminAiUsageRepository;

    @Override
    public AdminAiUsageResult getAiUsage(AdminAiUsageUnit unit, int page) {
        LocalDate today = LocalDate.now(SEOUL);

        return unit == AdminAiUsageUnit.DAILY ? daily(today, page) : monthly(today, page);
    }

    // 일별 구간 (page 0이면 오늘까지 30일, 1이면 그 앞 30일)
    private AdminAiUsageResult daily(LocalDate today, int page) {
        // 1. 구간을 구한다
        LocalDate end = today.minusDays((long) DAILY_DAYS * page);
        LocalDate start = end.minusDays(DAILY_DAYS - 1);

        // 2. 전일 대비를 구하려고 구간 하루 전부터 읽는다
        Map<LocalDate, Integer> counts = new HashMap<>();
        for (AdminAiUsagePoint point : adminAiUsageRepository.findBetween(start.minusDays(1), end)) {
            counts.put(point.date(), point.count());
        }

        // 3. 날짜마다 값과 전일 대비를 채운다 (기록이 없는 날은 0)
        List<AdminAiUsageResult.Item> items = new ArrayList<>();
        boolean empty = true;
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            int count = counts.getOrDefault(day, 0);
            int previous = counts.getOrDefault(day.minusDays(1), 0);
            items.add(new AdminAiUsageResult.Item(day.toString(), count, (long) (count - previous),
                    day.equals(today)));
            if (count > 0) {
                empty = false;
            }
        }

        return build(AdminAiUsageUnit.DAILY, start.toString(), end.toString(), today, start, page, empty, items);
    }

    // 월별 구간 (page 0이면 이번 달까지 12개월, 1이면 그 앞 12개월)
    private AdminAiUsageResult monthly(LocalDate today, int page) {
        // 1. 구간을 구한다
        YearMonth currentMonth = YearMonth.from(today);
        YearMonth endMonth = currentMonth.minusMonths((long) MONTHLY_MONTHS * page);
        YearMonth startMonth = endMonth.minusMonths(MONTHLY_MONTHS - 1);

        // 2. 전월 대비를 구하려고 구간 한 달 전부터 읽어서 달마다 더한다
        Map<YearMonth, Long> sums = new HashMap<>();
        for (AdminAiUsagePoint point : adminAiUsageRepository.findBetween(
                startMonth.minusMonths(1).atDay(1), endMonth.atEndOfMonth())) {
            sums.merge(YearMonth.from(point.date()), (long) point.count(), Long::sum);
        }

        // 3. 달마다 값과 전월 대비를 채운다 (진행 중인 달은 비교할 수 없어 null)
        List<AdminAiUsageResult.Item> items = new ArrayList<>();
        boolean empty = true;
        for (YearMonth month = startMonth; !month.isAfter(endMonth); month = month.plusMonths(1)) {
            long count = sums.getOrDefault(month, 0L);
            long previous = sums.getOrDefault(month.minusMonths(1), 0L);
            boolean current = month.equals(currentMonth);
            items.add(new AdminAiUsageResult.Item(month.toString(), count, current ? null : count - previous,
                    current));
            if (count > 0) {
                empty = false;
            }
        }

        return build(AdminAiUsageUnit.MONTHLY, startMonth.toString(), endMonth.toString(), today,
                startMonth.atDay(1), page, empty, items);
    }

    // 이전/다음 버튼 상태를 붙여 결과를 만든다
    private AdminAiUsageResult build(AdminAiUsageUnit unit, String periodStart, String periodEnd, LocalDate today,
                                     LocalDate windowStart, int page, boolean empty,
                                     List<AdminAiUsageResult.Item> items) {
        // 가장 오래된 기록이 이 구간보다 앞이면 이전 구간이 있다
        boolean hasPrevious = adminAiUsageRepository.findEarliestDate()
                .map(earliest -> earliest.isBefore(windowStart))
                .orElse(false);

        return new AdminAiUsageResult(unit, periodStart, periodEnd, today, hasPrevious, page > 0, empty, items);
    }

}
