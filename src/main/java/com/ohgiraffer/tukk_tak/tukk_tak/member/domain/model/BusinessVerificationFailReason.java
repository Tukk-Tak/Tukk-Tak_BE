package com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model;

/*
 * comment.
 *  사업자 인증 실패 사유
 *  MISMATCH: 국세청 정보와 불일치, CLOSED: 폐업, API_ERROR: 국세청 호출 장애/타임아웃
 * */

public enum BusinessVerificationFailReason {
    MISMATCH,
    CLOSED,
    API_ERROR
}
