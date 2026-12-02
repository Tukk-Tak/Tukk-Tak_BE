package com.ohgiraffer.tukk_tak.tukk_tak.site.application.port;

public interface LockMemberPort {
    // 트랜잭션이 끝날 때까지 회원 행을 잠금 (같은 회원의 신규 저장을 한 줄로 세움)
    void lockMember(Long memberId);
}
