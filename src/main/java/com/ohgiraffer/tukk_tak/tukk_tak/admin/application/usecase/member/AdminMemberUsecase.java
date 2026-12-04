package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.member.AdminMemberListResult;

/*
 * comment.
 *  관리자 회원 조회 입구 (회원 목록)
 * */

public interface AdminMemberUsecase {

    // 회원(관리자 포함)을 가입 최신순으로 한 페이지 조회한다 (keyword가 있으면 검색)
    AdminMemberListResult getMembers(String keyword, int page, int size);

}
