package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;

/*
* comment.
*  회원별 가장 최근 인증 실패 상태 (조회용 값)
* */

public record AdminMemberAttemptRow(
        Long memberId,
        BusinessVerifyStatus status
) {
}
