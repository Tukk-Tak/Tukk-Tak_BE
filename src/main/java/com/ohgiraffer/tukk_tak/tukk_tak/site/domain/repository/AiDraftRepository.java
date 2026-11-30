package com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;

import java.util.Optional;

public interface AiDraftRepository {

    AiDraft save(AiDraft aiDraft);

    Optional<AiDraft> findById(Long id);

    // 회원당 생성 중인 요청 1건 제한 확인용
    boolean existsByMemberIdAndStatus(Long memberId, AiDraftStatus status);
}