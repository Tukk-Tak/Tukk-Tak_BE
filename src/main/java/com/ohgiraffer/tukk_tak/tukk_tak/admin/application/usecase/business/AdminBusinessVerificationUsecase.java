package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business.AdminBusinessVerificationListResult;

/*
 * comment.
 *  관리자 사업자 인증 조회 입구 (인증 내역)
 * */

public interface AdminBusinessVerificationUsecase {

    // 전체 회원의 사업자 인증 내역을 최신 인증순으로 한 페이지 조회한다
    AdminBusinessVerificationListResult getVerifications(int page, int size);

}
