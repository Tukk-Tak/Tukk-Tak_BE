package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * comment.
 *  링크명 확인 요청 (쿼리스트링: ?slug=myshop&siteId=1)
 *  siteId는 재배포할 때 "내가 이미 쓰는 링크명"을 쓸 수 있는 것으로 보려고 받는다. 처음 배포하면 생략한다.
 * */

public record SlugCheckRequest(
        @NotBlank(message = "링크명은 필수입니다.")
        @Size(max = 50, message = "링크명이 너무 깁니다.")
        String slug,

        Long siteId
) {
}
