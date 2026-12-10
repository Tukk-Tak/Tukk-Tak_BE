package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.Deployment;

import java.time.LocalDateTime;

/*
 * comment.
 *  배포 기록 저장소 포트(인터페이스)
 * */

public interface DeploymentRepository {

    // 배포 기록을 저장한다
    Deployment save(Deployment deployment);

    // 사이트에서 공개 중인(SUCCESS) 배포를 모두 CLOSED로 바꾸고, 바꾼 개수를 돌려준다
    int closeAllActiveBySiteId(Long siteId, LocalDateTime closedAt);

    // 배포 기록이 저장돼 있는지 확인한다 (커밋 결과가 불명확할 때 실제로 남았는지 보는 용도)
    boolean existsById(Long id);

}
