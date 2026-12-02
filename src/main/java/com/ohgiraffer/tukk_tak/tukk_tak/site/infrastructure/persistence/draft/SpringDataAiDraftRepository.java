package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SpringDataAiDraftRepository extends MongoRepository<AiDraftDocument, Long> {

    boolean existsByMemberIdAndStatus(Long memberId, AiDraftStatus status);

    List<AiDraftDocument> findByStatusAndCreatedAtBeforeOrderById(
            AiDraftStatus status, LocalDateTime createdAt, Pageable pageable);

    List<AiDraftDocument> findByMemberIdAndStatusOrderByIdDesc(Long memberId, AiDraftStatus status);
}
