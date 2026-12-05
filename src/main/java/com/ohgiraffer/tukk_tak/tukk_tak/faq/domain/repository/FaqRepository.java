package com.ohgiraffer.tukk_tak.tukk_tak.faq.domain.repository;

import java.util.Optional;

public interface FaqRepository {

    Optional<String> findAnswerByQuestion(String question);
}
