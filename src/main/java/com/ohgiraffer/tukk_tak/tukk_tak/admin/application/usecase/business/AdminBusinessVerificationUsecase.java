package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business.AdminBusinessVerificationListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;

/*
 * comment.
 *  관리자 사업자 인증 조회 입구 (인증 내역)
 * */

public interface AdminBusinessVerificationUsecase {

    // 승인과 반려/오류를 합쳐 최신순으로 한 페이지 조회한다 (keyword가 있으면 검색, status가 있으면 그 상태만)
    AdminBusinessVerificationListResult getVerifications(String keyword, BusinessVerifyStatus status, int page, int size);

}
