package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port;

/*
 * comment.
 *  회원의 현재 플랜이 허용하는 동시 배포 수를 알려주는 포트 (구현은 구독 쪽 어댑터가 맡는다)
 * */

public interface GetPublishLimitPort {

    // 동시에 배포할 수 있는 사이트 수 (0이면 배포 불가)
    int getPublishLimit(Long memberId);

}
