package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command;

/*
 * comment.
 *  배포 요청 (로그인한 회원이 사이트를 배포한다)
 * */

public record DeployCommand(
        Long memberId,      // 배포하는 회원 (토큰에서 꺼낸 값)
        Long siteId,        // 배포할 사이트
        String slug         // 링크명
) {
}
