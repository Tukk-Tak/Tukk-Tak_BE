package com.ohgiraffer.tukk_tak.tukk_tak.faq.domain.exception;

import com.ohgiraffer.tukk_tak.tukk_tak.global.response.ApiErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@Order(0)
@RestControllerAdvice
public class FaqExceptionHandler {

    // 존재하지 않는 질문
    @ExceptionHandler(FaqNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleFaqNotFound(FaqNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "FAQ_NOT_FOUND", e.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(ApiErrorResponse.of(status.value(), code, message));
    }
}
