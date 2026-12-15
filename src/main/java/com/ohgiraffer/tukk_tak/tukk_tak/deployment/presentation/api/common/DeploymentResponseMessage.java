package com.ohgiraffer.tukk_tak.tukk_tak.deployment.presentation.api.common;

/*
 * comment.
 *  배포 응답 메시지 상수
 * */

public class DeploymentResponseMessage {

    public static final String DEPLOYED = "사이트를 배포했어요.";
    public static final String SLUG_CHECKED = "링크명을 확인했어요.";
    public static final String INVALID_SLUG = "링크명은 영문 소문자, 숫자, 하이픈으로 3~20자까지 쓸 수 있고, 하이픈으로 시작하거나 끝날 수 없어요.";
    public static final String RESERVED_SLUG = "사용할 수 없는 링크명이에요.";
    public static final String SLUG_TAKEN = "이미 사용 중인 링크명이에요.";
    public static final String SLUG_CHANGE_NOT_ALLOWED = "한 번 정한 링크명은 바꿀 수 없어요.";
    public static final String CONTENT_NOT_FOUND = "저장된 사이트 내용이 없어요. 먼저 사이트를 저장해 주세요.";
    public static final String CANCELED = "배포를 취소했어요.";
    public static final String PUBLIC_SITE_FETCHED = "배포된 사이트를 불러왔어요.";
    public static final String PUBLIC_SITE_LIST_FETCHED = "공개된 사이트 목록을 불러왔어요.";
    public static final String NOT_PUBLISHED = "배포 중인 사이트가 아니에요.";
    public static final String DEPLOY_FAILED = "배포에 실패했어요. 잠시 후 다시 시도해 주세요.";

    private DeploymentResponseMessage() {
    }

}
