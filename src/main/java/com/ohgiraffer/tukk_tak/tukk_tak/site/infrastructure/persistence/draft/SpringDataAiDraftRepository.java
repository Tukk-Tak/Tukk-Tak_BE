package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataAiDraftRepository extends MongoRepository<AiDraftDocument, Long> {

    boolean existsByMemberIdAndStatus(Long memberId, AiDraftStatus status);
}
