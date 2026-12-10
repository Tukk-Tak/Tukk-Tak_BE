package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment.AdminDeploymentListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.deployment.AdminDeploymentUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request.AdminSearchRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.deployment.AdminDeploymentErrorListResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.deployment.AdminDeploymentListResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  관리자 배포 API 컨트롤러 (/admin/deployments)
 *  /admin/** 은 SecurityConfig에서 ADMIN 권한만 접근할 수 있게 막혀 있다.
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/deployments")
public class AdminDeploymentController {

    private final AdminDeploymentUsecase adminDeploymentUsecase;

    /*
     * comment.
     *  배포 사이트 목록 조회 API
     *  지금 공개 중인 사이트를 최신 배포순으로 한 페이지씩 보여준다. (page는 0부터, size는 기본 10건)
     *  keyword로 제작자(닉네임, 이름)와 사이트 링크를 검색한다.
     * */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminDeploymentListResponse>> getDeployments(
            @Valid AdminSearchRequest request) {
        AdminDeploymentListResult result = adminDeploymentUsecase.getDeployments(
                request.keyword(), request.page(), request.size());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.DEPLOYMENT_LIST_FETCHED,
                AdminResponseMessage.DEPLOYMENT_LIST_FETCHED, AdminDeploymentListResponse.from(result)));
    }

    /*
     * comment.
     *  배포 오류 목록 조회 API
     *  배포에 실패한 기록을 최신순으로 한 페이지씩 보여준다. 검색 대상은 배포 사이트 목록과 같다.
     * */
    @GetMapping("/errors")
    public ResponseEntity<ApiResponse<AdminDeploymentErrorListResponse>> getDeploymentErrors(
            @Valid AdminSearchRequest request) {
        AdminDeploymentListResult result = adminDeploymentUsecase.getDeploymentErrors(
                request.keyword(), request.page(), request.size());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.DEPLOYMENT_ERROR_LIST_FETCHED,
                AdminResponseMessage.DEPLOYMENT_ERROR_LIST_FETCHED, AdminDeploymentErrorListResponse.from(result)));
    }


}
