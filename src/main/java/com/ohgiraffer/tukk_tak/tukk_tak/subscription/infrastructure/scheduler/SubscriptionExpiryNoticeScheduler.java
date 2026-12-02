package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.scheduler;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.service.SubscriptionExpiryNotifier;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.Subscription;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  매일 10:00(한국 시간)에 이용권 만료가 며칠 남은 회원에게 알림을 보낸다.
 *  만료일이 정확히 (오늘 + N일)인 구독만 대상이라 같은 구독에 알림이 한 번만 간다.
 *  같거나 높은 플랜의 예약 구독이 이어지면 한도가 줄지 않으니 보내지 않는다.
 *  서버가 한 대라는 전제다 (여러 대로 늘리면 중복 실행을 막는 락이 필요하다).
 * */

@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionExpiryNoticeScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionExpiryNotifier subscriptionExpiryNotifier;

    // 만료 며칠 전에 알릴지
    @Value("${subscription.expire-notice-days:3}")
    private int noticeDays;

    @Scheduled(cron = "0 0 10 * * *", zone = "Asia/Seoul")
    public void notifyExpireSoon() {
        LocalDate today = LocalDate.now(SEOUL);
        LocalDate targetDate = today.plusDays(noticeDays);

        // 회원별로 그 날 끝나는 가장 높은 플랜 하나만 본다
        Map<Long, PlanName> highestByMember = new HashMap<>();
        for (Subscription subscription : subscriptionRepository.findPaidEndingOn(targetDate)) {
            highestByMember.merge(subscription.getMemberId(), subscription.getPlanName(),
                    (a, b) -> a.compareTo(b) >= 0 ? a : b);
        }

        int sent = 0;
        int failed = 0;
        for (Map.Entry<Long, PlanName> entry : highestByMember.entrySet()) {
            Long memberId = entry.getKey();
            PlanName plan = entry.getValue();
            try {
                if (isLastDay(memberId, plan, targetDate, today)) {
                    subscriptionExpiryNotifier.notifyExpireSoon(memberId, plan, targetDate);
                    sent++;
                }
            } catch (RuntimeException e) {
                failed++;
                log.error("[SUBSCRIPTION-EXPIRE-NOTICE-FAILED] memberId={}", memberId, e);
            }
        }
        log.info("[SUBSCRIPTION-EXPIRE-NOTICE] 날짜={}, 대상={}, 발송={}, 실패={}",
                targetDate, highestByMember.size(), sent, failed);
    }

    // 같거나 높은 플랜 중 이 날이 이용 마지막 날일 때만 true (이어지는 예약 구독이 있으면 false)
    private boolean isLastDay(Long memberId, PlanName plan, LocalDate targetDate, LocalDate today) {
        List<PlanName> sameOrHigher = Arrays.stream(PlanName.values())
                .filter(p -> p.compareTo(plan) >= 0)
                .toList();
        return subscriptionRepository.findLatestEndDate(memberId, sameOrHigher, today)
                .map(targetDate::equals)
                .orElse(false);
    }

}
