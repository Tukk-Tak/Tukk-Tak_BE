package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.business.AdminBusinessVerificationListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.business.AdminBusinessVerificationUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business.AdminBusinessVerificationRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * comment.
 *  관리자 사업자 인증 조회 서비스
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminBusinessVerificationService implements AdminBusinessVerificationUsecase {

    private final AdminBusinessVerificationRepository adminBusinessVerificationRepository;

    @Override
    public AdminBusinessVerificationListResult getVerifications(String keyword, BusinessVerifyStatus status,
                                                                int page, int size) {
        // 1. 인증 내역(승인, 반려, 오류)을 최신순으로 한 페이지 가져온다 (status가 있으면 그 상태만)
        AdminBusinessVerificationPage verificationPage =
                adminBusinessVerificationRepository.findPage(keyword, status, page, size);

        // 2. 전체 페이지 수를 계산한다 (나머지가 있으면 한 페이지 더)
        int totalPages = (int) ((verificationPage.totalElements() + size - 1) / size);

        return new AdminBusinessVerificationListResult(verificationPage.content(), page, size,
                verificationPage.totalElements(), totalPages, verificationPage.counts());
    }

}
