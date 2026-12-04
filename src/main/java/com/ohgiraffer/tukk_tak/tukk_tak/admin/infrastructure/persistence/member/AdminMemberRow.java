package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.LoginType;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;

import java.time.Instant;

/*
 * comment.
 *  회원 한 줄을 읽어오는 조회용 값 (플랜과 사업자 인증 여부는 따로 읽어 어댑터에서 합친다)
 * */

public record AdminMemberRow(
        Long id,
        String nickname,
        String name,
        String email,
        LoginType loginType,
        MemberStatus status,
        Instant createdAt
) {
}
