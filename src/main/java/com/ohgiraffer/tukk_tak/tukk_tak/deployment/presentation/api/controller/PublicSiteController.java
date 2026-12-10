package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.PublicSiteQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response.PublicSiteResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * comment.
 *  배포된 사이트 조회 API 컨트롤러 (/deployments/public)
 *  로그인 없이 누구나 부른다. (SecurityConfig에서 permitAll)
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/deployments/public")
public class PublicSiteController {

    private final PublicSiteQueryUsecase publicSiteQueryUsecase;

    /*
     * comment.
     *  배포된 사이트 조회 API
     *  링크명으로 배포한 시점의 사이트(theme, rows)를 돌려준다. 볼 수 없는 경우는 모두 404다.
     * */
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<PublicSiteResponse>> getPublicSite(@PathVariable String slug) {

        PublicSiteResponse response = PublicSiteResponse.from(publicSiteQueryUsecase.getPublicSite(slug));

        return ResponseEntity.ok(ApiResponse.success(DeploymentResponseCode.PUBLIC_SITE_FETCHED,
                DeploymentResponseMessage.PUBLIC_SITE_FETCHED, response));
    }

}
