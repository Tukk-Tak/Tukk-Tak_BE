package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.adapter.scheduler;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.service.SubscriptionExpirer;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/*
 * comment.
 *  매일 00:05(한국 시간)에 만료된 구독을 정리한다.
 *  회원 한 명이 실패해도 다른 회원은 계속 처리하고, 실패한 회원은 다음 실행 때 다시 잡힌다.
 *  서버가 한 대라는 전제다 (여러 대로 늘리면 중복 실행을 막는 락이 필요하다).
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionExpirationScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionExpirer subscriptionExpirer;

    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Seoul")
    public void expireSubscriptions() {
        LocalDate today = LocalDate.now(SEOUL);
        List<Long> memberIds = subscriptionRepository.findMemberIdsWithExpired(today);

        int failed = 0;
        for (Long memberId : memberIds) {
            try {
                subscriptionExpirer.expire(memberId, today);
            } catch (RuntimeException e) {
                failed++;
                log.error("[SUBSCRIPTION-EXPIRE-FAILED] memberId={}", memberId, e);
            }
        }
        log.info("[SUBSCRIPTION-EXPIRE] 대상={}, 실패={}", memberIds.size(), failed);
    }

}
