package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business;

import java.util.List;

/*
 * comment.
 *  관리자 사업자 인증 내역 한 페이지 (도메인이 Spring Data의 Page를 알지 않도록 직접 만든 값)
 * */

public record AdminBusinessVerificationPage(
        List<AdminBusinessVerification> content,
        long totalElements,                         // 현재 조건(검색어, 상태)에 맞는 건수
        AdminBusinessVerificationCounts counts      // 상태별 건수 (검색어만 반영)
) {
}
