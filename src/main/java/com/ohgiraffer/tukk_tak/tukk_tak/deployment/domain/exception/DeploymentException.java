package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception;

/*
 * comment.
 *  배포 전용 예외
 *  실패 종류(DeploymentFailure)만 들고 있고, 상태코드와 문구는 DeploymentExceptionHandler가 정한다.
 * */

public class DeploymentException extends RuntimeException {

  private final DeploymentFailure failure;

  private DeploymentException(DeploymentFailure failure, Throwable cause) {
    super(failure.name(), cause);
    this.failure = failure;
  }

  public DeploymentFailure getFailure() {
    return failure;
  }

  // 링크명 형식이 맞지 않는 경우
  public static DeploymentException invalidSlug() { return new DeploymentException(DeploymentFailure.INVALID_SLUG, null); }

  // 쓸 수 없는 예약어인 경우
  public static DeploymentException reservedSlug() { return new DeploymentException(DeploymentFailure.RESERVED_SLUG, null); }

  // 이미 다른 사이트가 쓰는 링크명인 경우
  public static DeploymentException slugTaken() { return new DeploymentException(DeploymentFailure.SLUG_TAKEN, null); }

  // 이미 정한 링크명을 바꾸려는 경우
  public static DeploymentException slugChangeNotAllowed() { return new DeploymentException(DeploymentFailure.SLUG_CHANGE_NOT_ALLOWED, null); }

  // 저장된 사이트 내용이 없는 경우
  public static DeploymentException contentNotFound() { return new DeploymentException(DeploymentFailure.CONTENT_NOT_FOUND, null); }

  // 배포 중이 아닌 사이트를 취소하려는 경우
  public static DeploymentException notPublished() { return new DeploymentException(DeploymentFailure.NOT_PUBLISHED, null); }

  // 배포 작업이 실패한 경우 (원인을 같이 들고 있어서 서버 로그에서 볼 수 있다)
  public static DeploymentException deployFailed(Throwable cause) { return new DeploymentException(DeploymentFailure.DEPLOY_FAILED, cause); }

}
