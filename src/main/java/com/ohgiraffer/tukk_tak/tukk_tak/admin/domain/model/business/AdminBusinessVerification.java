package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.VerifyMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 사업자 인증 내역 한 줄 (조회 전용 값)
 *  인증 정보는 인증 내역, 닉네임과 이름은 회원에서 온다.
 * */

public record AdminBusinessVerification(
        Long verificationId,
        Long memberId,
        String nickname,
        String name,
        String businessNumber,          // 숫자 10자리 (마스킹은 응답에서 한다)
        String ceoName,
        LocalDate openDate,
        VerifyMethod verifyMethod,      // AUTO: 국세청 API, MANUAL: 관리자 수동
        BusinessVerifyStatus status,    // 지금은 APPROVED만 저장된다
        LocalDateTime verifiedAt
) {
}
