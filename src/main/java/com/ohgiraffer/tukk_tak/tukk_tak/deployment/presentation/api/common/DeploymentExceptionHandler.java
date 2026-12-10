package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentException;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentFailure;
import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
 * comment.
 *  DeploymentException을 응답으로 바꾸는 핸들러
 *  전역 핸들러보다 먼저 적용되도록 우선순위를 가장 높게 둔다.
 * */

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DeploymentExceptionHandler {

    // 상태코드, 응답 코드, 문구를 한 묶음으로 다루기 위한 내부 구조
    private record Spec(HttpStatus status, String code, String message) {}

    @ExceptionHandler(DeploymentException.class)
    public ResponseEntity<ApiErrorResponse> handleDeployment(DeploymentException exception) {
        Spec spec = specOf(exception.getFailure());
        return ResponseEntity.status(spec.status())
                .body(ApiErrorResponse.of(spec.status().value(), spec.code(), spec.message()));
    }

    // switch 식이라 DeploymentFailure에 값을 추가하고 여기를 안 고치면 컴파일 에러가 난다 (매핑 누락 방지)
    private Spec specOf(DeploymentFailure failure) {
        return switch (failure) {
            case INVALID_SLUG -> new Spec(HttpStatus.BAD_REQUEST,
                    DeploymentResponseCode.INVALID_SLUG, DeploymentResponseMessage.INVALID_SLUG);
            case RESERVED_SLUG -> new Spec(HttpStatus.BAD_REQUEST,
                    DeploymentResponseCode.RESERVED_SLUG, DeploymentResponseMessage.RESERVED_SLUG);
            case SLUG_TAKEN -> new Spec(HttpStatus.CONFLICT,
                    DeploymentResponseCode.SLUG_TAKEN, DeploymentResponseMessage.SLUG_TAKEN);
            case SLUG_CHANGE_NOT_ALLOWED -> new Spec(HttpStatus.BAD_REQUEST,
                    DeploymentResponseCode.SLUG_CHANGE_NOT_ALLOWED, DeploymentResponseMessage.SLUG_CHANGE_NOT_ALLOWED);
            case CONTENT_NOT_FOUND -> new Spec(HttpStatus.BAD_REQUEST,
                    DeploymentResponseCode.CONTENT_NOT_FOUND, DeploymentResponseMessage.CONTENT_NOT_FOUND);
            case NOT_PUBLISHED -> new Spec(HttpStatus.CONFLICT,
                    DeploymentResponseCode.NOT_PUBLISHED, DeploymentResponseMessage.NOT_PUBLISHED);
            case DEPLOY_FAILED -> new Spec(HttpStatus.INTERNAL_SERVER_ERROR,
                    DeploymentResponseCode.DEPLOY_FAILED, DeploymentResponseMessage.DEPLOY_FAILED);
        };
    }

}
