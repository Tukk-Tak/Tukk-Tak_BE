package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port;

/*
 * comment.
 *  사이트 소유 회원이 정상(ACTIVE) 회원인지 확인하는 포트
 * */

public interface OwnerStatusPort {

    // 정상 회원이면 true (탈퇴했거나 없으면 false)
    boolean isActive(Long memberId);

}
