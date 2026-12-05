package com.ohgiraffer.tukk_tak.tukk_tak.faq.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataFaqRepository extends JpaRepository<FaqJpaEntity,Long> {

    @Query("select f.answer from FaqJpaEntity f where f.question = :question")
    Optional<String> findAnswerByQuestion(@Param("question") String question);
}
