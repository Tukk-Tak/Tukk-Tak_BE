package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuCount {
    UP_TO_5("5개 이하"),
    FROM_6_TO_15("6~15개"),
    FROM_16("16개 이상");

    private final String label;
}
