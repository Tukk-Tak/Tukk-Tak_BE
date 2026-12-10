package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business.AdminBusinessVerificationListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.business.AdminBusinessVerificationUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request.AdminSearchRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.business.AdminBusinessVerificationListResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  관리자 사업자 인증 API 컨트롤러 (/admin/business-verifications)
 *  /admin/** 은 SecurityConfig에서 ADMIN 권한만 접근할 수 있게 막혀 있다.
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/business-verifications")
public class AdminBusinessVerificationController {

    private final AdminBusinessVerificationUsecase adminBusinessVerificationUsecase;

    /*
     * comment.
     *  사업자 인증 내역 조회 API
     *  승인, 반려, 오류 내역을 합쳐 최신순으로 한 페이지씩 보여준다. (page는 0부터, size는 기본 10건)
     *  keyword로 닉네임, 이름, 사업자번호를 검색한다. 사업자번호는 뒤 5자리를 가려서 내려준다.
     * */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminBusinessVerificationListResponse>> getVerifications(
            @Valid AdminSearchRequest request) {
        AdminBusinessVerificationListResult result = adminBusinessVerificationUsecase.getVerifications(
                request.keyword(), request.page(), request.size());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.BUSINESS_VERIFICATION_LIST_FETCHED,
                AdminResponseMessage.BUSINESS_VERIFICATION_LIST_FETCHED,
                AdminBusinessVerificationListResponse.from(result)));
    }

}
