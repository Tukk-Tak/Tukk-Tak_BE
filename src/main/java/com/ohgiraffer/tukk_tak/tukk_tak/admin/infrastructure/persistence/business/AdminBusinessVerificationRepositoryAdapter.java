package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business.AdminBusinessVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

/*
 * comment.
 *  AdminBusinessVerificationRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class AdminBusinessVerificationRepositoryAdapter implements AdminBusinessVerificationRepository {

    private final AdminBusinessVerificationJpaRepository jpaRepository;

    @Override
    public AdminBusinessVerificationPage findPage(int page, int size) {
        Page<AdminBusinessVerification> result = jpaRepository.findAllHistory(PageRequest.of(page, size));
        return new AdminBusinessVerificationPage(result.getContent(), result.getTotalElements());
    }

}
