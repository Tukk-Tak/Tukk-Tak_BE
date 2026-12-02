package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Industry {
    KOREAN("한식"),
    CAFE_DESSERT("카페·디저트"),
    SNACK("분식"),
    WESTERN("양식"),
    PUB("술집"),
    CUSTOM("직접 입력");

    private final String label;
}