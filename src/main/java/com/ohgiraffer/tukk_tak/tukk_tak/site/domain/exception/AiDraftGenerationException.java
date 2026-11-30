package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception;

public class AiDraftGenerationException extends RuntimeException {
    public AiDraftGenerationException(String message) {
        super(message);
    }

    public AiDraftGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
