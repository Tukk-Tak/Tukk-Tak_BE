package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.deployment.AdminDeploymentListResult;

/*
 * comment.
 *  관리자 배포 조회 입구 (배포 사이트 목록, 배포 오류 목록)
 * */

public interface AdminDeploymentUsecase {

    // 지금 공개 중인 사이트를 최신 배포순으로 한 페이지 조회한다 (keyword가 있으면 검색)
    AdminDeploymentListResult getDeployments(String keyword, int page, int size);

    // 배포에 실패한 기록을 최신순으로 한 페이지 조회한다 (keyword가 있으면 검색)
    AdminDeploymentListResult getDeploymentErrors(String keyword, int page, int size);


}
