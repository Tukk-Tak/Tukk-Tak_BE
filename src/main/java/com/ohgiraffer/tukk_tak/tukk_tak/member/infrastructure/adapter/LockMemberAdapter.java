package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.LockMemberPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LockMemberAdapter implements LockMemberPort {

    private final MemberJpaRepository memberJpaRepository;

    @Override
    public void lockMember(Long memberId) {
        memberJpaRepository.findByIdForUpdate(memberId)
                .orElseThrow(() -> new IllegalStateException("회원이 없어요. memberId=" + memberId));
    }
}