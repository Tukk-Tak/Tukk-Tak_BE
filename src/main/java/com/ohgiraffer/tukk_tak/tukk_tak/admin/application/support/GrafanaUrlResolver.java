package com.ohgiraffer.tukk_tak.tukk_tak.admin.application.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/*
 * comment.
 *  배포 주소의 링크명으로 그라파나 주소를 만든다
 *  app.deployment.grafana-url-template의 {slug} 자리에 링크명을 넣는다. 설정이 비어 있으면 null이다.
 *  (예: https://grafana.example.com/d/site?var-slug={slug})
 * */

@Component
public class GrafanaUrlResolver {

    private final String template;

    public GrafanaUrlResolver(@Value("${app.deployment.grafana-url-template:}") String template) {
        this.template = template;
    }

    public String resolve(String deploymentUrl) {
        if (template == null || template.isBlank() || deploymentUrl == null) {
            return null;
        }
        // 배포 주소의 마지막 경로 조각이 링크명이다
        String trimmed = deploymentUrl.endsWith("/")
                ? deploymentUrl.substring(0, deploymentUrl.length() - 1) : deploymentUrl;
        String slug = trimmed.substring(trimmed.lastIndexOf('/') + 1);
        return template.replace("{slug}", slug);
    }

}
