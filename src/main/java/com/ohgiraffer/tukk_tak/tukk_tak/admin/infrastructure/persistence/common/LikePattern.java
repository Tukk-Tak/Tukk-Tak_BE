package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.common;

/*
 * comment.
 *  LIKE 검색 패턴을 만든다
 *  검색어의 % _ 가 와일드카드로 먹히지 않게 이스케이프하고 앞뒤에 %를 붙인다. (이스케이프 문자는 !, 쿼리에 escape '!'를 함께 쓴다)
 * */

public class LikePattern {

    private LikePattern() {}

    public static String contains(String keyword) {
        String escaped = keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

}
