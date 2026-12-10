package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.service.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.result.member.AdminMemberListResult;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.application.usecase.member.AdminMemberUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMemberPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.member.AdminMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

/*
 * comment.
 *  관리자 회원 조회 서비스
 *  플랜은 한국 시간 기준 오늘 이용 중인 구독으로 정한다.
 * */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminMemberService implements AdminMemberUsecase {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final AdminMemberRepository adminMemberRepository;

    @Override
    public AdminMemberListResult getMembers(String keyword, int page, int size) {
        // 1. 회원 한 페이지를 가져온다 (플랜과 사업자 인증 상태까지 함께 채워진다)
        AdminMemberPage memberPage = adminMemberRepository.findPage(keyword, page, size, LocalDate.now(SEOUL));

        // 2. 전체 페이지 수를 계산한다 (나머지가 있으면 한 페이지 더)
        int totalPages = (int) ((memberPage.totalElements() + size - 1) / size);

        return new AdminMemberListResult(memberPage.content(), page, size,
                memberPage.totalElements(), totalPages);
    }

}
