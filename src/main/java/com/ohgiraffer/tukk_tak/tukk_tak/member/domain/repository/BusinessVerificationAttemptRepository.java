package com.ohgiraffer.tukk_tak.tukk_tak.member.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationAttempt;

/*
 * comment.
 *  사업자 인증 실패 기록 저장소 포트(인터페이스)
 * */

public interface BusinessVerificationAttemptRepository {

    BusinessVerificationAttempt save(BusinessVerificationAttempt attempt);

}
