package com.ohgiraffer.tukk_tak.tukk_tak.site.presentation;

import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiResponse;
import com.ohgiraffer.tukk_tak.tukk_tak.global.security.user.CustomUserPrincipal;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.command.CreateAiDraftCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.command.SaveSiteCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftCommandUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.site.SiteCommandUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.site.SiteQueryUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.request.CreateAiDraftRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.request.SaveSiteRequest;
import com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.response.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/site")
public class SiteController {

    private final SiteCommandUsecase siteCommandUsecase;
    private final SiteQueryUsecase siteQueryUsecase;
    private final AiDraftCommandUsecase aiDraftCommandUsecase;
    private final AiDraftQueryUsecase aiDraftQueryUsecase;

    @PutMapping("/save") // 저장/수정
    public ResponseEntity<ApiResponse<SaveSiteResponse>> saveSite(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @RequestBody @Valid SaveSiteRequest request
    ){

        SaveSiteResponse result =SaveSiteResponse.from(
                siteCommandUsecase.saveSite(
                        new SaveSiteCommand(customUserPrincipal.getId(), request.siteId(),request.aiDraftId(),
                                        request.title(),request.theme(),request.rows())));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.SAVE_SUCCESS,
                        SiteResponseMessage.SAVE_SUCCESS,
                        result
                ));
    }

    @DeleteMapping("/{siteId}") // 삭제
    public ResponseEntity<ApiResponse<Void>> deleteSite(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @PathVariable Long siteId
    ){
        siteCommandUsecase.deleteSite(siteId, customUserPrincipal.getId());

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.DELETE_SUCCESS,
                        SiteResponseMessage.DELETE_SUCCESS
                ));
    }

    @GetMapping("/list") // 사이트 목록
    public ResponseEntity<ApiResponse<GetSiteList>> getSites(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal
    ) {
        GetSiteList result = GetSiteList.from(
                siteQueryUsecase.getSiteList(customUserPrincipal.getId()));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.GET_SUCCESS,
                        SiteResponseMessage.GET_SUCCESS,
                        result
                ));
    }

    // 이미지 업로드
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadSiteImage>> uploadImage(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @RequestPart("image") MultipartFile image
    ) {
        UploadSiteImage result = UploadSiteImage.from(
                siteCommandUsecase.uploadImage(customUserPrincipal.getId(), image));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.IMAGE_UPLOAD_SUCCESS,
                        SiteResponseMessage.IMAGE_UPLOAD_SUCCESS,
                        result
                ));
    }

    @GetMapping("/{siteId}") // 사이트 상세 조회
    public ResponseEntity<ApiResponse<GetSiteDetail>> getSite(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @PathVariable Long siteId
    ) {
        GetSiteDetail result = GetSiteDetail.from(
                siteQueryUsecase.getSite(siteId, customUserPrincipal.getId()));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.GET_SUCCESS,
                        SiteResponseMessage.GET_SUCCESS,
                        result
                ));
    }

    @PostMapping("/ai/generate")
    public ResponseEntity<ApiResponse<CreateAiDraftResponse>> createAiDraft(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @RequestBody @Valid CreateAiDraftRequest request
    ) {
        CreateAiDraftResponse response = CreateAiDraftResponse.from(
                aiDraftCommandUsecase.createAiDraft(new CreateAiDraftCommand(
                        customUserPrincipal.getId(),
                        request.storeName(),
                        request.industry(),
                        request.industryCustom(),
                        request.location(),
                        request.moodKeywords(),
                        request.colors(),
                        request.moodDescription(),
                        request.menuCount(),
                        request.photoCount(),
                        request.footerItems(),
                        request.businessHours(),
                        request.businessPhone(),
                        request.address(),
                        request.highlights(),
                        request.customHighlights()
                ))
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.accepted(
                        SiteResponseCode.AI_DRAFT_CREATE_SUCCESS,
                        SiteResponseMessage.AI_DRAFT_CREATE_SUCCESS,
                        response
                ));
    }

    @GetMapping("/ai/{draftId}") // AI 초안 결과 조회
    public ResponseEntity<ApiResponse<GetAiDraftResponse>> getAiDraft(
            @AuthenticationPrincipal CustomUserPrincipal customUserPrincipal,
            @PathVariable Long draftId
    ) {
        GetAiDraftResponse response = GetAiDraftResponse.from(
                aiDraftQueryUsecase.getAiDraft(draftId, customUserPrincipal.getId()));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        SiteResponseCode.GET_SUCCESS,
                        SiteResponseMessage.GET_SUCCESS,
                        response
                ));
    }
}