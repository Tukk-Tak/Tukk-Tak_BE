package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MoodKeyword {
    COZY("아늑한"),
    MODERN("모던한"),
    LUXURIOUS("고급스러운"),
    CASUAL("캐주얼한"),
    TRENDY("트렌디한"),
    VINTAGE("빈티지한"),
    NATURAL("내추럴한"),
    EMOTIONAL("감성적인"),
    LIVELY("활기찬"),
    TRADITIONAL("전통적인");

    private final String label;
}
