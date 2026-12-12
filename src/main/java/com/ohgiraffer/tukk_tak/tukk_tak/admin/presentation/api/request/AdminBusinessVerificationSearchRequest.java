package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/*
 * comment.
 *  관리자 사업자 인증 내역 조회 요청 (쿼리스트링: ?page=0&size=10&keyword=홍길동&status=REJECTED)
 *  status는 APPROVED, REJECTED, ERROR 중 하나이고, 안 보내면 전체를 보여준다.
 * */

public record AdminBusinessVerificationSearchRequest(
        @Min(value = 0, message = "페이지는 0 이상이어야 합니다.")
        Integer page,

        @Min(value = 1, message = "한 페이지 크기는 1 이상이어야 합니다.")
        @Max(value = 50, message = "한 페이지 크기는 50 이하여야 합니다.")
        Integer size,

        @Size(max = 50, message = "검색어는 50자 이하여야 합니다.")
        String keyword,

        BusinessVerifyStatus status
) {
    public AdminBusinessVerificationSearchRequest {
        if (page == null) {
            page = 0;
        }
        if (size == null) {
            size = 10;
        }
        keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
    }

    // PENDING은 저장하지 않는 상태라 검색 대상이 아니다 (생략하거나 APPROVED, REJECTED, ERROR만 허용)
    @AssertTrue(message = "status는 APPROVED, REJECTED, ERROR 중 하나여야 합니다.")
    public boolean isStatusAllowed() {
        return status != BusinessVerifyStatus.PENDING;
    }
}
