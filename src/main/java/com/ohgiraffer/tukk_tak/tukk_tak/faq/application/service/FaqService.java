package com.ohgiraffer.tukk_tak.tukk_tak.faq.application.service;

import com.ohgiraffer.tukk_tak.tukk_tak.faq.application.usecase.FaqUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.faq.domain.exception.FaqNotFoundException;
import com.ohgiraffer.tukk_tak.tukk_tak.faq.domain.repository.FaqRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FaqService implements FaqUsecase {

    private final FaqRepository faqRepository;

    @Override
    public String getFaqAnswer(String question) {
        return faqRepository.findAnswerByQuestion(question)
                .orElseThrow(() -> new FaqNotFoundException("해당 질문에 대한 답을 찾을 수 없어요."));
    }
}
