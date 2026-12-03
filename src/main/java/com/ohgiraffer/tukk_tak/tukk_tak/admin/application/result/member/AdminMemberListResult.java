package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMember;

import java.util.List;

/*
 * comment.
 *  관리자 회원 목록 조회 결과 (한 페이지)
 * */

public record AdminMemberListResult(
        List<AdminMember> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 회원 수
        int totalPages          // 전체 페이지 수
) {
}
