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
 *  이벤트는 같은 트랜잭션에서 동기로 전달되므로, 리스너가 예외를 던지면 이 회원의 만료 처리도 롤백되고 다음 실행 때 다시 시도된다.
 *  주의: 사이트 도메인의 SubscriptionChangedEvent 리스너(한도 초과 사이트 비공개 처리)는 아직 구현되지 않았다.
 *  리스너가 생기기 전에는 만료돼도 게시된 사이트는 그대로 남는다.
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
