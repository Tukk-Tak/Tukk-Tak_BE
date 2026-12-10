package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.LoginType;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;

import java.time.Instant;

/*
 * comment.
 *  관리자 회원 목록 한 줄 (조회 전용 값)
 *  회원 정보는 회원, 플랜은 오늘 이용 중인 구독, 사업자 인증 여부는 인증 내역에서 온다.
 * */

public record AdminMember(
        Long id,
        String nickname,
        String name,
        String email,
        LoginType loginType,
        MemberStatus status,            // ACTIVE: 정상, WITHDRAWN: 탈퇴
        PlanName planName,              // 오늘 이용 중인 가장 높은 플랜 (없으면 FREE)
        AdminBusinessStatus businessStatus, // 사업자 인증 상태 (NONE/APPROVED/REJECTED/ERROR)
        Instant createdAt
) {
}
