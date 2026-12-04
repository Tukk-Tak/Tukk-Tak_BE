package com.ohgiraffer.tukk_tak.tukk_tak.admin.presentation.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/*
 * comment.
 *  관리자 회원 목록 조회 요청 (쿼리스트링: ?page=0&size=10&keyword=홍길동)
 *  keyword는 닉네임(사업장명), 이름, 이메일에서 찾는다. 비어 있으면 전체를 보여준다.
 * */

public record AdminMemberListRequest(
        @Min(value = 0, message = "페이지는 0 이상이어야 합니다.")
        Integer page,

        @Min(value = 1, message = "한 페이지 크기는 1 이상이어야 합니다.")
        @Max(value = 50, message = "한 페이지 크기는 50 이하여야 합니다.")
        Integer size,

        @Size(max = 50, message = "검색어는 50자 이하여야 합니다.")
        String keyword
) {
    public AdminMemberListRequest {
        if (page == null) {
            page = 0;
        }
        if (size == null) {
            size = 10;
        }
        keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
    }
}
