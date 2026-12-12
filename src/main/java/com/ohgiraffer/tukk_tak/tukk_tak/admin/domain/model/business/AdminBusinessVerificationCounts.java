package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business;

/*
 * comment.
 *  관리자 사업자 인증 내역의 상태별 건수 (검색어는 반영하고, 상태 필터는 반영하지 않는다)
 * */

public record AdminBusinessVerificationCounts(
        long total,         // 전체 (승인 + 반려 + 오류)
        long approved,      // 승인
        long rejected,      // 반려
        long error          // 오류
) {
}
