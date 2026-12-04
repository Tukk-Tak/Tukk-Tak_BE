package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.member.AdminMemberListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.member.AdminMemberUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.common.AdminResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request.AdminPageRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.member.AdminMemberListResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  관리자 회원 API 컨트롤러 (/admin/members)
 *  /admin/** 은 SecurityConfig에서 ADMIN 권한만 접근할 수 있게 막혀 있다.
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/members")
public class AdminMemberController {

    private final AdminMemberUsecase adminMemberUsecase;

    /*
     * comment.
     *  회원 목록 조회 API
     *  관리자 계정을 포함해 가입 최신순으로 한 페이지씩 보여준다. (page는 0부터, size는 기본 10건)
     *  keyword로 닉네임/사업장명, 이름, 이메일을 검색한다. 탈퇴 회원도 status로 구분해서 함께 내려준다.
     * */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminMemberListResponse>> getMembers(@Valid AdminMemberListRequest request) {
        AdminMemberListResult result = adminMemberUsecase.getMembers(
                request.keyword(), request.page(), request.size());

        return ResponseEntity.ok(ApiResponse.success(AdminResponseCode.MEMBER_LIST_FETCHED,
                AdminResponseMessage.MEMBER_LIST_FETCHED, AdminMemberListResponse.from(result)));
    }

}
