package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsageUnit;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/*
 * comment.
 *  AI 사용 횟수 그래프 조회 요청 (쿼리스트링: ?unit=DAILY&page=0)
 *  안 보내면 일별, 가장 최근 구간으로 본다. page는 클수록 과거이고 1000으로 막아 날짜 계산이 넘치지 않게 한다.
 * */

public record AdminAiUsageRequest(
        AdminAiUsageUnit unit,

        @Min(value = 0, message = "페이지는 0 이상이어야 합니다.")
        @Max(value = 1000, message = "페이지는 1000 이하여야 합니다.")
        Integer page
) {
    public AdminAiUsageRequest {
        // 값을 안 보내면 기본값으로 채운다
        if (unit == null) {
            unit = AdminAiUsageUnit.DAILY;
        }
        if (page == null) {
            page = 0;
        }
    }
}
