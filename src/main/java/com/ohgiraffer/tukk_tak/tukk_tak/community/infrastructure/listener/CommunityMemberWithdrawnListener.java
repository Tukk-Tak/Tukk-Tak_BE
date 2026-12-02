package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.listener;

import com.ohgiraffer.tukk_tak.tukk_tak.auth.domain.event.MemberWithdrawnEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommunityMemberWithdrawnListener {

    private final PostRepository postRepository;

    @EventListener
    public void handle(MemberWithdrawnEvent event) {
        try {
            postRepository.softDeleteAllByMemberId(event.memberId(), LocalDateTime.now());
        } catch (Exception e) {
            log.warn("탈퇴 회원의 게시글 삭제에 실패했어요. memberId={}", event.memberId(), e);
        }
    }
}