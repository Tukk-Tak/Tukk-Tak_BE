package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AiDraftRepositoryAdapter implements AiDraftRepository {

    private static final String SEQUENCE_NAME = "ai_draft";

    private final MongoSequenceGenerator mongoSequenceGenerator;
    private final SpringDataAiDraftRepository springDataAiDraftRepository;

    @Override
    public AiDraft save(AiDraft aiDraft) {
        AiDraftDocument document = AiDraftDocument.fromDomain(aiDraft);
        if (document.getId() == null) {
            document.assignId(mongoSequenceGenerator.next(SEQUENCE_NAME));
        }
        return springDataAiDraftRepository.save(document).toDomain();
    }

    @Override
    public Optional<AiDraft> findById(Long id) {
        return springDataAiDraftRepository.findById(id).map(AiDraftDocument::toDomain);
    }

    @Override
    public boolean existsByMemberIdAndStatus(Long memberId, AiDraftStatus status) {
        return springDataAiDraftRepository.existsByMemberIdAndStatus(memberId, status);
    }

    @Override
    public List<AiDraft> findByMemberIdAndStatusOrderByIdDesc(Long memberId, AiDraftStatus status) {
        return springDataAiDraftRepository.findByMemberIdAndStatusOrderByIdDesc(memberId, status).stream()
                .map(AiDraftDocument::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        springDataAiDraftRepository.deleteById(id);
    }
}