package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Highlight {
    TAKEOUT_DELIVERY("포장·배달 가능"),
    PARKING("주차 가능"),
    PET_FRIENDLY("반려동물 동반"),
    RESERVATION("예약 가능"),
    GROUP_SEATING("단체석"),
    WIFI("와이파이");

    private final String label;
}
