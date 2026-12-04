package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member;

import java.util.List;

/*
 * comment.
 *  관리자 회원 목록 한 페이지 (도메인이 Spring Data의 Page를 알지 않도록 직접 만든 값)
 * */

public record AdminMemberPage(
        List<AdminMember> content,
        long totalElements          // 전체 회원 수
) {
}
