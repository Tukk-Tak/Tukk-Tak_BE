package com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.event;

/*
 * comment.
 *  구독 변경 이벤트
 *  구독이 만료되거나 결제 취소로 취소된 뒤 발행한다. 현재 플랜이 달라졌을 수 있으니 사이트 같은 도메인은
 *  이 이벤트를 받아서 한도에 맞게 정리한다. 플랜은 담지 않고, 받는 쪽이 직접 조회한다.
 * */

public record SubscriptionChangedEvent(
        Long memberId   // 구독이 바뀐 회원
) {
}
