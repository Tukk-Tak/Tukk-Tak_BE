package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member;

/*
 * comment.
 *  관리자 화면의 사업자 인증 상태
 *  NONE: 인증을 안 한 회원과 관리자, APPROVED: 승인, REJECTED: 반려, ERROR: 오류
 *  대기(PENDING)는 존재하지 않는다.
 * */

public enum AdminBusinessStatus {
        NONE,
        APPROVED,
        REJECTED,
        ERROR
}
