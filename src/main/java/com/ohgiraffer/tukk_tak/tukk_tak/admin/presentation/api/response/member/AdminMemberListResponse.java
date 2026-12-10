package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.response.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.member.AdminMemberListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminBusinessStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMember;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.LoginType;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/*
 * comment.
 *  관리자 회원 목록 응답 (한 페이지)
 * */

public record AdminMemberListResponse(
        List<AdminMemberItem> content,
        int page,               // 현재 페이지 (0부터)
        int size,               // 한 페이지 크기
        long totalElements,     // 전체 회원 수
        int totalPages          // 전체 페이지 수
) {
    public static AdminMemberListResponse from(AdminMemberListResult result) {
        return new AdminMemberListResponse(
                result.content().stream().map(AdminMemberItem::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    // 회원 목록 한 줄
    public record AdminMemberItem(
            Long memberId,
            String nickname,
            String name,
            String email,
            LoginType loginType,        // LOCAL: 자체 가입, GOOGLE: 구글 가입
            MemberStatus status,        // ACTIVE: 정상, WITHDRAWN: 탈퇴
            PlanName planName,          // 오늘 이용 중인 플랜 (없으면 FREE)
            AdminBusinessStatus businessStatus,   // 사업자 인증 상태 (NONE/APPROVED/REJECTED/ERROR)
            LocalDateTime createdAt     // 가입일시 (한국 시간)
    ) {

        private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

        public static AdminMemberItem from(AdminMember member) {
            return new AdminMemberItem(member.id(), member.nickname(), member.name(), member.email(),
                    member.loginType(), member.status(), member.planName(), member.businessStatus(),
                    LocalDateTime.ofInstant(member.createdAt(), SEOUL));
        }

    }
}
