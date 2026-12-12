package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business.AdminBusinessVerificationListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationCounts;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationFailReason;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.VerifyMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/*
 * comment.
 *  관리자 사업자 인증 내역 응답 (한 페이지)
 * */

public record AdminBusinessVerificationListResponse(
        List<AdminBusinessVerificationItem> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 현재 조건(검색어, 상태)에 맞는 건수
        int totalPages,         // 전체 페이지 수
        VerificationCounts counts   // 탭에 쓰는 상태별 건수 (검색어는 반영하고 상태 필터는 반영하지 않는다)
) {
    public static AdminBusinessVerificationListResponse from(AdminBusinessVerificationListResult result) {
        return new AdminBusinessVerificationListResponse(
                result.content().stream().map(AdminBusinessVerificationItem::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages(),
                VerificationCounts.from(result.counts()));
    }

    // 상태별 건수
    public record VerificationCounts(
            long total,         // 전체 (승인 + 반려 + 오류)
            long approved,      // 승인
            long rejected,      // 반려
            long error          // 오류
    ) {
        public static VerificationCounts from(AdminBusinessVerificationCounts counts) {
            return new VerificationCounts(counts.total(), counts.approved(), counts.rejected(), counts.error());
        }
    }

    // 사업자 인증 내역 한 줄
    public record AdminBusinessVerificationItem(
            Long verificationId,
            Long memberId,
            String nickname,
            String name,
            String businessNumber,          // 사업자등록번호 전체 (예: 123-45-67890)
            String ceoName,                 // 반려/오류 건은 null
            LocalDate openDate,             // 반려/오류 건은 null
            VerifyMethod verifyMethod,      // AUTO: 국세청 API, MANUAL: 관리자 수동 (반려/오류 건은 null)
            BusinessVerifyStatus status,    // APPROVED: 승인, REJECTED: 반려, ERROR: 오류
            BusinessVerificationFailReason failReason,  // MISMATCH: 불일치, CLOSED: 폐업, API_ERROR: 국세청 장애 (승인 건은 null)
            LocalDateTime verifiedAt        // 승인 건은 인증 시각, 반려/오류 건은 시도 시각
    ) {

        public static AdminBusinessVerificationItem from(AdminBusinessVerification v) {
            return new AdminBusinessVerificationItem(v.verificationId(), v.memberId(), v.nickname(), v.name(),
                    format(v.businessNumber()), v.ceoName(), v.openDate(), v.verifyMethod(), v.status(),
                    v.failReason(), v.verifiedAt());
        }

        // 숫자 10자리를 123-45-67890 꼴로 보여 준다 (관리자 화면이라 가리지 않는다. 자리 수가 다르면 저장된 값 그대로 준다)
        private static String format(String businessNumber) {
            if (businessNumber == null || businessNumber.length() != 10) {
                return businessNumber;
            }
            return businessNumber.substring(0, 3) + "-" + businessNumber.substring(3, 5) + "-" + businessNumber.substring(5);
        }

    }
}
