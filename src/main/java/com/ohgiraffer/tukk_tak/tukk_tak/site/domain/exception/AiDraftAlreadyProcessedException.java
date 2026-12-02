package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception;

public class AiDraftAlreadyProcessedException extends RuntimeException {
    public AiDraftAlreadyProcessedException(String message) {
        super(message);
    }
}
