package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMemberPage;

import java.time.LocalDate;

/*
 * comment.
 *  관리자 회원 조회 저장소 포트(인터페이스)
 * */

public interface AdminMemberRepository {

    // 회원(관리자 포함)을 가입 최신순으로 한 페이지 가져온다 (keyword가 있으면 닉네임/이름/이메일로 검색)
    AdminMemberPage findPage(String keyword, int page, int size, LocalDate today);

}
