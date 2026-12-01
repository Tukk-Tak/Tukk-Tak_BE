package com.ohgiraffer.tukk_tak.tukk_tak.site.application.port;

import java.time.LocalDate;
import java.util.Optional;

public interface UpdateAiUsagePort {

    // ai 초안 생성요청할 때 일단 사용량을 +1하고서
    // 초안 생성 실패하면 -1

    Optional<AiUsageCharge> increaseAiUsage(Long memberId);

    void decreaseAiUsage(Long subscriptionId, LocalDate cycleStart);

    // 어느 구독의 어느 주기에서 올렸는지
    record AiUsageCharge(
            Long subscriptionId,
            LocalDate cycleStart
    ) {
    }
}