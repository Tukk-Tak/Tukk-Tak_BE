package com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model;

import lombok.Getter;

import java.time.LocalDateTime;

/*
 * comment.
 *  사업자 인증 실패 기록 도메인 모델 (DB를 모르는 순수 자바 객체)
 *  성공(APPROVED)은 business_verification에 저장하고, 실패(REJECTED/ERROR)만 여기에 남긴다.
 * */

@Getter
public class BusinessVerificationAttempt {

    private final Long id;
    private final Long memberId;
    private final String businessNumber;
    private final BusinessVerifyStatus status;                  // REJECTED, ERROR
    private final BusinessVerificationFailReason failReason;
    private final LocalDateTime attemptedAt;

    public BusinessVerificationAttempt(Long id, Long memberId, String businessNumber, BusinessVerifyStatus status,
                                       BusinessVerificationFailReason failReason, LocalDateTime attemptedAt) {
        this.id = id;
        this.memberId = memberId;
        this.businessNumber = businessNumber;
        this.status = status;
        this.failReason = failReason;
        this.attemptedAt = attemptedAt;
    }

    public static BusinessVerificationAttempt of(Long memberId, String businessNumber, BusinessVerifyStatus status,
                                                 BusinessVerificationFailReason failReason, LocalDateTime attemptedAt) {
        return new BusinessVerificationAttempt(null, memberId, businessNumber, status, failReason, attemptedAt);
    }

}
