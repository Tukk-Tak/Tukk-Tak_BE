package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;

/*
 * comment.
 *  회원별로 오늘 이용 중인 구독의 플랜을 읽어오는 조회용 값
 * */

public record AdminMemberPlanRow(
        Long memberId,
        PlanName planName
) {
}
