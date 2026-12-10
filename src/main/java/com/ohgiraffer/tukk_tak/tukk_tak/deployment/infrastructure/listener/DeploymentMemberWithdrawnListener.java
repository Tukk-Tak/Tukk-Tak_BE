package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.auth.domain.event.MemberWithdrawnEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase.DeploymentTakeDownUsecase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/*
 * comment.
 *  회원 탈퇴 시 그 회원이 배포 중인 사이트를 전부 내린다.
 *  탈퇴를 막으면 안 되므로 실패해도 로그만 남긴다. (WithdrawalService가 트랜잭션 없이 발행하는 동기 이벤트)
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class DeploymentMemberWithdrawnListener {

    private final DeploymentTakeDownUsecase deploymentTakeDownUsecase;

    @EventListener
    public void handle(MemberWithdrawnEvent event) {
        try {
            deploymentTakeDownUsecase.takeDownAllByMember(event.memberId());
        } catch (RuntimeException e) {
            log.error("[deployment] 탈퇴 회원 사이트 내리기 실패 | memberId={}", event.memberId(), e);
        }
    }

}
