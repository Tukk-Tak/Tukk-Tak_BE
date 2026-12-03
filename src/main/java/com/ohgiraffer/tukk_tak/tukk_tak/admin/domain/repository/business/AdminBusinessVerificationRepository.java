package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;

/*
 * comment.
 *  관리자 사업자 인증 조회 저장소 포트(인터페이스)
 * */

public interface AdminBusinessVerificationRepository {

    // 전체 회원의 사업자 인증 내역을 최신 인증순으로 한 페이지 가져온다 (page는 0부터)
    AdminBusinessVerificationPage findPage(int page, int size);

}
