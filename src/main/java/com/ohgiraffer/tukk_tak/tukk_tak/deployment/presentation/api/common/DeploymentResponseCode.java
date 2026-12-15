package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common;

/*
 * comment.
 *  배포 응답 코드 상수 (도메인마다 자기 응답 코드를 가진다는 팀 규칙)
 * */

public class DeploymentResponseCode {

    public static final String DEPLOYED = "DEPLOYMENT-DEPLOYED";
    public static final String SLUG_CHECKED = "DEPLOYMENT-SLUG-CHECKED";
    public static final String INVALID_SLUG = "DEPLOYMENT-INVALID-SLUG";
    public static final String RESERVED_SLUG = "DEPLOYMENT-RESERVED-SLUG";
    public static final String SLUG_TAKEN = "DEPLOYMENT-SLUG-TAKEN";
    public static final String SLUG_CHANGE_NOT_ALLOWED = "DEPLOYMENT-SLUG-CHANGE-NOT-ALLOWED";
    public static final String CONTENT_NOT_FOUND = "DEPLOYMENT-CONTENT-NOT-FOUND";
    public static final String CANCELED = "DEPLOYMENT-CANCELED";
    public static final String PUBLIC_SITE_FETCHED = "DEPLOYMENT-PUBLIC-SITE-FETCHED";
    public static final String PUBLIC_SITE_LIST_FETCHED = "DEPLOYMENT-PUBLIC-SITE-LIST-FETCHED";
    public static final String NOT_PUBLISHED = "DEPLOYMENT-NOT-PUBLISHED";
    public static final String DEPLOY_FAILED = "DEPLOYMENT-DEPLOY-FAILED";

    private DeploymentResponseCode() {
    }

}
