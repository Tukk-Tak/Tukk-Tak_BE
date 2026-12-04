package com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.usecase;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.command.DeployCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.result.DeploymentResult;

/*
 * comment.
 *  배포 쓰기 입구
 * */

public interface DeploymentCommandUsecase {

    // 사이트를 배포한다 (이미 배포 중이면 재배포로 발행본을 교체한다)
    DeploymentResult deploy(DeployCommand command);

}
