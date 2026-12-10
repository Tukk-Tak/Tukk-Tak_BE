package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.controller;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command.DeployCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentCommandUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseCode;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common.DeploymentResponseMessage;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request.DeployRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.request.SlugCheckRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response.DeploymentResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.response.SlugCheckResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.security.user.CustomUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/*
 * comment.
 *  배포 API 컨트롤러 (/deployments)
 *  로그인한 회원만 쓸 수 있다. (SecurityConfig의 anyRequest().authenticated())
 * */

@RestController
@RequiredArgsConstructor
@RequestMapping("/deployments")
public class DeploymentController {

    private final DeploymentCommandUsecase deploymentCommandUsecase;
    private final DeploymentQueryUsecase deploymentQueryUsecase;

    /*
     * comment.
     *  링크명 확인 API
     *  배포 모달에서 링크명을 입력할 때 쓸 수 있는지 미리 확인한다. (최종 방어는 배포할 때의 DB UNIQUE 제약)
     * */
    @GetMapping("/slug-check")
    public ResponseEntity<ApiResponse<SlugCheckResponse>> checkSlug(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid SlugCheckRequest request) {

        SlugCheckResponse response = SlugCheckResponse.from(
                deploymentQueryUsecase.checkSlug(principal.getId(), request.slug(), request.siteId()));

        return ResponseEntity.ok(ApiResponse.success(DeploymentResponseCode.SLUG_CHECKED,
                DeploymentResponseMessage.SLUG_CHECKED, response));
    }

    /*
     * comment.
     *  배포 API
     *  저장한 사이트를 링크명으로 공개한다. 이미 배포 중인 사이트에 다시 요청하면 발행본을 새 내용으로 교체한다.
     * */
    @PostMapping
    public ResponseEntity<ApiResponse<DeploymentResponse>> deploy(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestBody @Valid DeployRequest request) {

        DeploymentResponse response = DeploymentResponse.from(deploymentCommandUsecase.deploy(
                new DeployCommand(principal.getId(), request.siteId(), request.slug())));

        return ResponseEntity.ok(ApiResponse.success(DeploymentResponseCode.DEPLOYED,
                DeploymentResponseMessage.DEPLOYED, response));
    }

    /*
     * comment.
     *  배포 취소 API
     *  배포를 내리고 사이트를 초안으로 돌린다. 링크명은 그대로 남아서 다시 배포하면 같은 주소를 쓴다.
     * */
    @DeleteMapping("/{siteId}")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long siteId) {

        deploymentCommandUsecase.cancel(principal.getId(), siteId);

        return ResponseEntity.ok(ApiResponse.success(DeploymentResponseCode.CANCELED,
                DeploymentResponseMessage.CANCELED, null));
    }

}
