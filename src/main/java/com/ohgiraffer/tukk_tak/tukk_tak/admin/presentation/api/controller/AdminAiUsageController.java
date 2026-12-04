package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.dashboard.AdminAiUsageResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.dashboard.AdminAiUsageUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request.AdminAiUsageRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.dashboard.AdminAiUsageResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/dashboard/ai-usage")
public class AdminAiUsageController {

    private final AdminAiUsageUsecase adminAiUsageUsecase;

    /*
     * comment.
     *  AI 사용 횟수 그래프 조회 API
     *  일별(30일) 또는 월별(12개월) 막대 그래프 값을 한 구간씩 보여준다. (page 0이 가장 최근, 1부터 과거로 이동)
     * */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminAiUsageResponse>> getAiUsage(@Valid AdminAiUsageRequest request) {
        AdminAiUsageResult result = adminAiUsageUsecase.getAiUsage(request.unit(), request.page());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.AI_USAGE_FETCHED,
                AdminResponseMessage.AI_USAGE_FETCHED, AdminAiUsageResponse.from(result)));
    }

}
