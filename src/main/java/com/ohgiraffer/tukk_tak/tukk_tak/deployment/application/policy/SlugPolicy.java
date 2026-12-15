package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.policy;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

/*
 * comment.
 *  링크명 규칙
 *  영문 소문자, 숫자, 하이픈만 쓰고 3~20자이며, 하이픈으로 시작하거나 끝날 수 없다. 서비스 주소와 겹치는 예약어는 막는다.
 *  이미 다른 사이트가 쓰는지는 사이트 쪽에 물어봐야 해서 여기서는 보지 않는다.
 * */

@Component
public class SlugPolicy {

    private static final Pattern FORMAT = Pattern.compile("^[a-z0-9][a-z0-9-]{1,18}[a-z0-9]$");

    private static final Set<String> RESERVED = Set.of(
            "admin", "api", "auth", "login", "logout", "signup", "member", "mypage", "payment", "plan",
            "site", "sites", "public", "community", "notice", "faq", "notification", "deployment",
            "deployments", "www", "static", "assets", "error", "health", "sitemap");

    // 형식과 예약어만 검사한다 (문제가 없으면 AVAILABLE)
    public SlugCheckReason inspect(String slug) {
        if (slug == null || !FORMAT.matcher(slug).matches()) {
            return SlugCheckReason.INVALID_FORMAT;
        }
        if (RESERVED.contains(slug)) {
            return SlugCheckReason.RESERVED;
        }
        return SlugCheckReason.AVAILABLE;
    }

}
