package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationCounts;

import java.util.List;

/*
 * comment.
 *  관리자 사업자 인증 내역 조회 결과 (한 페이지)
 * */

public record AdminBusinessVerificationListResult(
        List<AdminBusinessVerification> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 현재 조건(검색어, 상태)에 맞는 건수
        int totalPages,         // 전체 페이지 수
        AdminBusinessVerificationCounts counts      // 상태별 건수
) {
}
