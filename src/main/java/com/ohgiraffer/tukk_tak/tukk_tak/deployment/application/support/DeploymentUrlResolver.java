package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/*
 * comment.
 *  링크명으로 공개 주소를 만든다 (기본 주소 + "/" + 링크명)
 *  기본 주소는 app.deployment.public-base-url 설정으로 바꾼다. 프론트의 공개 사이트 주소 형식과 같아야 한다.
 * */

@Component
public class DeploymentUrlResolver {

    private final String baseUrl;

    public DeploymentUrlResolver(@Value("${app.deployment.public-base-url:http://localhost:3030/s}") String baseUrl) {
        // 끝에 "/"가 붙어 있어도 한 번만 붙게 정리한다
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String resolve(String slug) {
        return baseUrl + "/" + slug;
    }

}
