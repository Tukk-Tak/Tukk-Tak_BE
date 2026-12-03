package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMemberPage;

import java.time.LocalDate;

/*
 * comment.
 *  관리자 회원 조회 저장소 포트(인터페이스)
 * */

public interface AdminMemberRepository {

    // 사업자 회원을 가입 최신순으로 한 페이지 가져온다 (page는 0부터, today는 이용 중인 플랜을 가리는 기준일)
    AdminMemberPage findPage(int page, int size, LocalDate today);

}
