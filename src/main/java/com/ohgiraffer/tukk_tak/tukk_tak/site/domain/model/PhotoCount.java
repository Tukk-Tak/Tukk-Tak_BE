package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PhotoCount {
    NONE("없음"),
    ONE("1장"),
    FROM_2_TO_5("2~5장"),
    FROM_6("6장 이상");

    private final String label;
}
