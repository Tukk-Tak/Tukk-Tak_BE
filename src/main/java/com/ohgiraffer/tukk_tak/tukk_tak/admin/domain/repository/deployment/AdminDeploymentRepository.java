package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.deployment;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.deployment.AdminDeploymentPage;

/*
 * comment.
 *  관리자 배포 조회 저장소 포트(인터페이스)
 * */

public interface AdminDeploymentRepository {

    // 지금 공개 중인 사이트를 최신 배포순으로 한 페이지 가져온다 (keyword가 있으면 제작자 닉네임/이름, 링크로 검색)
    AdminDeploymentPage findPublishedPage(String keyword, int page, int size);

    // 배포에 실패한 기록을 최신순으로 한 페이지 가져온다 (검색 대상은 위와 같다)
    AdminDeploymentPage findFailedPage(String keyword, int page, int size);

}
