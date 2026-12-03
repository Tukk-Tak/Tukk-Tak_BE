package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.GetWithdrawnMemberPort;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetWithdrawnMemberAdapter implements GetWithdrawnMemberPort {

    private final MemberJpaRepository jpaRepository;

    @Override
    public List<Long> getWithdrawnMemberIds() {
        return jpaRepository.findIdsByStatus(MemberStatus.WITHDRAWN);
    }
}