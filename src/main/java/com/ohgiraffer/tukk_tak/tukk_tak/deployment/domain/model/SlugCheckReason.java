package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model;

/*
 * comment.
 *  링크명 확인 결과 ENUM
 * */

public enum SlugCheckReason {
    AVAILABLE,          // 쓸 수 있음
    INVALID_FORMAT,     // 형식이 맞지 않음
    RESERVED,           // 쓸 수 없는 예약어
    TAKEN               // 이미 다른 사이트가 씀
}
