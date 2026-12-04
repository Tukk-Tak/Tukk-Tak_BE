package com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/*
 * comment.
 *  배포 기록 (배포를 시도할 때마다 한 줄씩 쌓인다)
 *  SUCCESS는 지금 공개 중인 배포, FAILED는 배포 작업이 실패한 기록, CLOSED는 공개가 끝난 배포(내려갔거나 재배포로 교체됨)다.
 *  사이트마다 SUCCESS는 최대 한 줄만 둔다.
 * */

@Getter
public class Deployment {

    // 실패 사유는 컬럼 길이(500자)에 맞춰 자른다
    private static final int MAX_FAIL_REASON_LENGTH = 500;

    private final Long id;
    private final Long siteId;
    private final String url;                   // 공개 주소 (실패한 배포도 시도한 주소를 남긴다)
    private final DeploymentStatus status;
    private final String failReason;            // 실패 사유 (실패가 아니면 null)
    private final LocalDateTime deployedAt;
    private final LocalDateTime closedAt;       // 공개가 끝난 시각 (공개 중이거나 실패면 null)

    @Builder
    private Deployment(Long id, Long siteId, String url, DeploymentStatus status, String failReason,
                       LocalDateTime deployedAt, LocalDateTime closedAt) {
        this.id = id;
        this.siteId = siteId;
        this.url = url;
        this.status = status;
        this.failReason = failReason;
        this.deployedAt = deployedAt;
        this.closedAt = closedAt;
    }

    // 배포 성공 기록
    public static Deployment success(Long siteId, String url, LocalDateTime deployedAt) {
        return Deployment.builder()
                .siteId(siteId)
                .url(url)
                .status(DeploymentStatus.SUCCESS)
                .deployedAt(deployedAt)
                .build();
    }

    // 배포 실패 기록 (사유가 너무 길면 자른다)
    public static Deployment failed(Long siteId, String url, String failReason, LocalDateTime deployedAt) {
        String reason = failReason != null && failReason.length() > MAX_FAIL_REASON_LENGTH
                ? failReason.substring(0, MAX_FAIL_REASON_LENGTH)
                : failReason;

        return Deployment.builder()
                .siteId(siteId)
                .url(url)
                .status(DeploymentStatus.FAILED)
                .failReason(reason)
                .deployedAt(deployedAt)
                .build();
    }

}
