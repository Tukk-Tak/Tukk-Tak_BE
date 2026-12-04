package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminDashboardSummary;

import java.time.Instant;
import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 대시보드 조회 저장소 포트(인터페이스)
 * */

public interface AdminDashboardRepository {

    // 회원과 사이트를 합쳐 요약한다 (이번 달 시작 시각 이후를 "이번 달"로 센다)
    // 회원 가입 시각은 Instant, 사이트 시각은 LocalDateTime으로 저장돼 있어서 둘 다 받는다
    AdminDashboardSummary summarize(Instant monthStartAt, LocalDateTime monthStartTime);

}
