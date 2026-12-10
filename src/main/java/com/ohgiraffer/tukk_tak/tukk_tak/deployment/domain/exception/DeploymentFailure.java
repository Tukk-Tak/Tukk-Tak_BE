package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception;

/*
 * comment.
 *  배포 실패 종류 ENUM
 *  HTTP 상태, 응답 코드, 문구는 모르고, presentation의 DeploymentExceptionHandler가 변환한다.
 * */

public enum DeploymentFailure {
    INVALID_SLUG,               // 링크명 형식이 맞지 않음 (400)
    RESERVED_SLUG,              // 쓸 수 없는 예약어 (400)
    SLUG_TAKEN,                 // 다른 사이트가 이미 쓰는 링크명 (409)
    SLUG_CHANGE_NOT_ALLOWED,    // 한 번 정한 링크명은 바꿀 수 없음 (400)
    CONTENT_NOT_FOUND,          // 저장된 사이트 내용이 없음 (400)
    NOT_PUBLISHED,              // 배포 중인 사이트가 아님 (409)
    DEPLOY_FAILED               // 배포 작업이 실패함 (500)
}
