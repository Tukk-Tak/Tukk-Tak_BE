package com.ohgiraffer.tukk_tak.tukk_tak.site.application.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/*
 *  rows 안의 사진 주소가 본인이 업로드한 사진인지 검사
 *  image, logo, images 아래의 url만 보고 footer의 social url은 검사하지 않는다
 * */

@Component
public class SiteImageUrlValidator {

    @Value("${cloud.aws.cloudfront.domain}")
    private String cloudFrontDomain;

    // 문제가 없으면 null 있으면 사유 반환
    public String findError(Long memberId, List<?> rows) {
        String prefix = cloudFrontDomain + "/site/" + memberId + "/";
        return find(rows, prefix);
    }

    private String find(Object node, String prefix) {
        if (node instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                Object key = entry.getKey();
                Object value = entry.getValue();

                String error = null;
                if ("image".equals(key) || "logo".equals(key)) {
                    error = checkImage(value, prefix);
                } else if ("images".equals(key) && value instanceof Collection<?> images) {
                    for (Object image : images) {
                        error = checkImage(image, prefix);
                        if (error != null) {
                            break;
                        }
                    }
                }
                if (error == null) {
                    error = find(value, prefix);
                }
                if (error != null) {
                    return error;
                }
            }
        } else if (node instanceof Collection<?> list) {
            for (Object element : list) {
                String error = find(element, prefix);
                if (error != null) {
                    return error;
                }
            }
        }
        return null;
    }

    private String checkImage(Object image, String prefix) {
        if (!(image instanceof Map<?, ?> map) || map.get("url") == null) {
            return null;
        }
        if (!(map.get("url") instanceof String url)) {
            return "사진 주소 형식이 올바르지 않아요.";
        }
        if (url.isBlank()) {
            return null;   // 아직 사진이 없는 자리
        }
        if (!url.startsWith(prefix) || url.contains("..")) {
            return "직접 올린 사진만 쓸 수 있어요.";
        }
        return null;
    }
}