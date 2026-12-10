package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command.DeployCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.policy.SlugPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.SitePublicationPort;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.DeploymentResult;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentCommandUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.exception.DeploymentException;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.domain.model.SlugCheckReason;
import com.ohgiraffer.tukk_tak.tukk_tak.global.exception.ResourceNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.exception.PlanException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/*
 * comment.
 *  배포 서비스
 *  @Transactional을 클래스에 붙이지 않았다. 실제 배포는 DeploymentExecutor가 트랜잭션 안에서 하고,
 *  여기서는 그 트랜잭션이 롤백된 뒤에 실패 기록을 따로 남기려는 것이다.
 *  플랜, 링크명, 없는 사이트 같은 "거절"은 기록하지 않고, 배포 작업 자체가 실패한 경우만 FAILED로 기록한다.
 * */

@Slf4j
@Service
@RequiredArgsConstructor
public class DeploymentCommandService implements DeploymentCommandUsecase {

    private final SlugPolicy slugPolicy;
    private final DeploymentExecutor deploymentExecutor;
    private final DeploymentFailureRecorder deploymentFailureRecorder;
    private final SitePublicationPort sitePublicationPort;
    private final DeploymentTakeDownUsecase deploymentTakeDownUsecase;

    @Override
    public DeploymentResult deploy(DeployCommand command) {

        // 1. 링크명 형식과 예약어 (DB를 보지 않아서 가장 먼저 한다)
        SlugCheckReason reason = slugPolicy.inspect(command.slug());
        if (reason == SlugCheckReason.INVALID_FORMAT) {
            throw DeploymentException.invalidSlug();
        }
        if (reason == SlugCheckReason.RESERVED) {
            throw DeploymentException.reservedSlug();
        }

        // 2. 배포 실행
        try {
            return deploymentExecutor.execute(command);

        } catch (PlanException | DeploymentException | ResourceNotFoundException e) {
            // 거절은 기록하지 않고 그대로 보낸다
            throw e;

        } catch (DataIntegrityViolationException e) {
            // 중복 확인과 저장 사이에 다른 사람이 같은 링크명을 먼저 차지한 경우만 링크명 중복으로 본다
            // (UNIQUE 제약이 마지막 방어선이다. 그 외 무결성 오류는 배포 실패로 기록한다)
            if (isSlugConflict(command)) {
                throw DeploymentException.slugTaken();
            }
            throw failed(command, e);

        } catch (RuntimeException e) {
            // 3. 배포 작업이 실패한 경우: 기록과 알림을 남기고 실패로 응답한다
            throw failed(command, e);
        }
    }

    @Override
    public void cancel(Long memberId, Long siteId) {
        deploymentTakeDownUsecase.cancel(memberId, siteId);
    }

    // 롤백이 끝난 뒤 다시 확인한다: 이 사이트는 링크명이 아직 없고, 그 링크명을 다른 사이트가 쓰고 있으면 충돌이다
    // 확인하다가 예외가 나면 링크명 충돌로 단정하지 않고 일반 실패로 처리한다
    private boolean isSlugConflict(DeployCommand command) {
        try {
            boolean siteHasNoSlug = sitePublicationPort.findSite(command.siteId())
                    .map(site -> site.slug() == null)
                    .orElse(false);
            return siteHasNoSlug && sitePublicationPort.existsSlug(command.slug());
        } catch (RuntimeException e) {
            log.warn("[deployment] 링크명 충돌 확인 실패 | siteId={} type={}", command.siteId(), e.getClass().getSimpleName());
            return false;
        }
    }

    // 실패를 로그와 기록으로 남기고, 응답용 예외를 만들어 돌려준다
    private DeploymentException failed(DeployCommand command, RuntimeException cause) {
        log.error("[deployment] 배포 실패 | memberId={} siteId={}", command.memberId(), command.siteId(), cause);
        recordFailure(command, cause);
        return DeploymentException.deployFailed(cause);
    }

    // 실패 기록 자체가 실패해도 원래 실패 응답은 그대로 나가게, 경고만 남긴다
    private void recordFailure(DeployCommand command, RuntimeException cause) {
        try {
            deploymentFailureRecorder.record(command.memberId(), command.siteId(), command.slug(), cause);
        } catch (RuntimeException e) {
            log.warn("[deployment] 실패 기록 저장 실패 | siteId={} type={}", command.siteId(), e.getClass().getSimpleName());
        }
    }

}
