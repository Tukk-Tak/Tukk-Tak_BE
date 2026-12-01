package com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.event.SubscriptionChangedEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/*
 * comment.
 *  회원 한 명의 만료된 구독을 EXPIRED로 바꾸고 구독 변경 이벤트를 발행한다.
 *  이벤트 리스너(사이트 비공개 처리)는 같은 트랜잭션에서 동기로 실행되어서,
 *  리스너가 실패하면 이 회원의 만료 처리도 롤백되고 다음 실행 때 다시 시도된다.
 * */

@Component
@RequiredArgsConstructor
public class SubscriptionExpirer {

    private final SubscriptionRepository subscriptionRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void expire(Long memberId, LocalDate today) {
        if (subscriptionRepository.markExpired(memberId, today) > 0) {
            eventPublisher.publishEvent(new SubscriptionChangedEvent(memberId));
        }
    }

}
