package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminAiUsageResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsageUnit;

/*
 * comment.
 *  관리자 AI 사용 횟수 조회 입구 (그래프)
 * */

public interface AdminAiUsageUsecase {

    // 일별(30일) 또는 월별(12개월) 구간의 AI 사용 횟수를 조회한다 (page 0이 가장 최근, 클수록 과거)
    AdminAiUsageResult getAiUsage(AdminAiUsageUnit unit, int page);

}
