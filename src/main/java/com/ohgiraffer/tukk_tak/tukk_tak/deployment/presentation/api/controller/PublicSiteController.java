package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.PublicSiteQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request.PublicSiteSlugSearchRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response.PublicSiteResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response.PublicSiteSlugListResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import jakarta.validation.Valid;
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

    /*
     * comment.
     *  공개된 사이트 링크명 목록 조회 API (검색 노출용 사이트맵)
     *  배포 중이고 소유자가 정상인 사이트의 링크명과 배포 시각을 페이지 단위로 돌려준다.
     *  sites는 링크명 예약어라 단일 조회(/{slug})와 경로가 겹치지 않는다.
     * */
    @GetMapping("/sites")
    public ResponseEntity<ApiResponse<PublicSiteSlugListResponse>> getPublicSiteSlugs(
            @Valid PublicSiteSlugSearchRequest request) {

        PublicSiteSlugListResponse response = PublicSiteSlugListResponse.from(
                publicSiteQueryUsecase.getPublicSiteSlugs(request.page(), request.size()));

        return ResponseEntity.ok(ApiResponse.success(DeploymentResponseCode.PUBLIC_SITE_LIST_FETCHED,
                DeploymentResponseMessage.PUBLIC_SITE_LIST_FETCHED, response));
    }

}
