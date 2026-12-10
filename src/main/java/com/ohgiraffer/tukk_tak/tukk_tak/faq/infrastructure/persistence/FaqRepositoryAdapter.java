package com.ohgiraffer.tukk_tak.tukk_tak.faq.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.faq.domain.repository.FaqRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FaqRepositoryAdapter implements FaqRepository {

    private final SpringDataFaqRepository springDataFaqRepository;

    @Override
    public Optional<String> findAnswerByQuestion(String question) {
        return springDataFaqRepository.findAnswerByQuestion(question);
    }
}
