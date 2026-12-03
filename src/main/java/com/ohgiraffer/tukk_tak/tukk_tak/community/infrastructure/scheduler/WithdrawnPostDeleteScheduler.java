package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.scheduler;

import com.ohgiraffer.tukk_tak.tukk_tak.community.application.port.GetWithdrawnMemberPort;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WithdrawnPostDeleteScheduler {

    private final GetWithdrawnMemberPort getWithdrawnMemberPort;
    private final PostRepository postRepository;

    // 매시 정각
    // 탈퇴 리스너에서 삭제에 실패해 남은 글을 정리
    @Scheduled(cron = "0 0 * * * *")
    public void deleteRemainingPosts() {
        List<Long> memberIds = getWithdrawnMemberPort.getWithdrawnMemberIds();
        if (memberIds.isEmpty()) {
            return;
        }

        int count = postRepository.softDeleteAllByMemberIds(memberIds, LocalDateTime.now());
        if (count > 0) {
            log.warn("탈퇴 회원의 남은 게시글을 삭제했어요. count={}", count);
        }
    }
}