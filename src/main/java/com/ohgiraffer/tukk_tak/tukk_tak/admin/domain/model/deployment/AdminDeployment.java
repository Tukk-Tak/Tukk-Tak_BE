package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment;

import java.time.LocalDateTime;

/*
 * comment.
 *  관리자 배포 목록 한 줄 (조회 전용 값)
 *  배포 기록은 deployment, 제작자(닉네임, 이름)는 사이트 주인인 회원에서 온다.
 *  공개 중인 배포는 failReason이 null이고, 오류 목록은 failReason이 채워져 있다.
 * */

public record AdminDeployment(
        Long deploymentId,
        Long memberId,
        String nickname,
        String name,
        String url,                 // 배포 주소 (오류 건은 배포하려던 주소)
        String failReason,          // 실패 사유 (공개 중인 배포는 null)
        LocalDateTime deployedAt    // 공개 중인 배포는 배포 시각, 오류 건은 실패 시각
) {
}
