package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationFailReason;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.VerifyMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 사업자 인증 내역 한 줄 (조회 전용 값)
 *  승인 건은 인증 내역, 반려/오류 건은 실패 기록에서 오고, 닉네임과 이름은 회원에서 온다.
 *  실패 건에는 대표자명, 개업일자, 인증 방식이 없어서 null이다.
 * */

public record AdminBusinessVerification(
        Long verificationId,                    // 승인과 실패는 id가 따로 증가하므로 status와 함께 써야 유일하다
        Long memberId,
        String nickname,
        String name,
        String businessNumber,                  // 숫자 10자리 (마스킹은 응답에서 한다)
        String ceoName,                         // 실패 건은 null
        LocalDate openDate,                     // 실패 건은 null
        VerifyMethod verifyMethod,              // AUTO: 국세청 API, MANUAL: 관리자 수동 (실패 건은 null)
        BusinessVerifyStatus status,            // APPROVED, REJECTED, ERROR
        BusinessVerificationFailReason failReason,  // MISMATCH, CLOSED, API_ERROR (승인 건은 null)
        LocalDateTime verifiedAt                // 승인 건은 인증 시각, 실패 건은 시도 시각
) {
}
