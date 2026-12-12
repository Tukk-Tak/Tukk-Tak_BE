package com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;

/*
 * comment.
 *  관리자 사업자 인증 조회 저장소 포트(인터페이스)
 * */

public interface AdminBusinessVerificationRepository {

    // 승인과 반려/오류를 합쳐 최신순으로 한 페이지 가져온다 (keyword가 있으면 닉네임/이름/사업자번호 검색, status가 있으면 그 상태만)
    AdminBusinessVerificationPage findPage(String keyword, BusinessVerifyStatus status, int page, int size);

}
