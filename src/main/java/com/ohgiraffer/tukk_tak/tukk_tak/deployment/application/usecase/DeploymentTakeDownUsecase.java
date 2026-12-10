package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase;

/*
 * comment.
 *  배포 내리기 입구
 *  본인이 취소하는 경우와, 탈퇴·사이트 삭제 같은 이벤트로 정리하는 경우를 모두 맡는다.
 * */

public interface DeploymentTakeDownUsecase {

    // 본인 사이트의 배포를 취소한다
    void cancel(Long memberId, Long siteId);

    // 회원이 배포 중인 사이트를 전부 내린다 (탈퇴)
    void takeDownAllByMember(Long memberId);

    // 현재 플랜의 배포 한도를 넘는 사이트를 내린다 (먼저 배포한 사이트부터 한도만큼 남긴다)
    void enforcePublishLimit(Long memberId);

    // 이미 지워진 사이트의 배포 기록과 발행본을 정리한다
    void cleanUpDeletedSite(Long siteId);

}
