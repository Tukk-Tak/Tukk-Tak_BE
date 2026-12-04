package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsagePoint;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  관리자 AI 사용 횟수 조회 저장소 포트(인터페이스)
 * */

public interface AdminAiUsageRepository {

    // 기간(시작일 이상, 종료일 이하) 안에 기록이 있는 날을 날짜순으로 가져온다
    List<AdminAiUsagePoint> findBetween(LocalDate from, LocalDate to);

    // 가장 오래된 기록의 날짜 (기록이 하나도 없으면 비어 있다)
    Optional<LocalDate> findEarliestDate();

}
