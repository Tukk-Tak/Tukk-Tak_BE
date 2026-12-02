package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FooterItem {
    ADDRESS("주소"),
    PHONE("매장 전화번호"),
    HOURS("영업시간"),
    SNS("SNS 링크");

    private final String label;
}
