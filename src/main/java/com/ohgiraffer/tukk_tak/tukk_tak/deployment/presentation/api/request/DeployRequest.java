package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * comment.
 *  배포 요청 (본문)
 *  링크명의 세부 규칙(영문 소문자, 숫자, 하이픈, 3~20자)은 서비스에서 검사한다. 여기서는 비었는지와 터무니없이 긴지만 막는다.
 * */

public record DeployRequest(
        @NotNull(message = "사이트 번호는 필수입니다.")
        Long siteId,

        @NotBlank(message = "링크명은 필수입니다.")
        @Size(max = 50, message = "링크명이 너무 깁니다.")
        String slug
) {
}
