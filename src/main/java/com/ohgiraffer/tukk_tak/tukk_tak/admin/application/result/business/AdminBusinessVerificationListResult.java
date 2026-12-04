package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;

import java.util.List;

/*
 * comment.
 *  관리자 사업자 인증 내역 조회 결과 (한 페이지)
 * */

public record AdminBusinessVerificationListResult(
        List<AdminBusinessVerification> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 인증 건수
        int totalPages          // 전체 페이지 수
) {
}
