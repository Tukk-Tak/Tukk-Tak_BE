package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.GetNicknamePort;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetNicknameAdapter implements GetNicknamePort {

    private final MemberJpaRepository jpaRepository;

    @Override
    public String getNickname(Long memberId) {
        return getNicknames(Set.of(memberId)).get(memberId);
    }

    @Override
    public Map<Long, String> getNicknames(Set<Long> memberIds) {
        if (memberIds.isEmpty()) {
            return Map.of();
        }

        return jpaRepository.findAllById(memberIds).stream()
                .collect(Collectors.toMap(MemberJpaEntity::getId, MemberJpaEntity::getNickname));
    }
}