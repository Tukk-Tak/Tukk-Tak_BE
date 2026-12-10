package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationAttempt;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.repository.BusinessVerificationAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/*
 * comment.
 *  BusinessVerificationAttemptRepository 포트의 구현체
 *  서비스가 트랜잭션이 없으므로 save() 한 번이 짧은 트랜잭션 하나로 처리된다.
 * */

@Repository
@RequiredArgsConstructor
public class BusinessVerificationAttemptRepositoryAdapter implements BusinessVerificationAttemptRepository {

    private final BusinessVerificationAttemptJpaRepository jpaRepository;

    @Override
    public BusinessVerificationAttempt save(BusinessVerificationAttempt attempt) {
        return jpaRepository.save(BusinessVerificationAttemptJpaEntity.fromDomain(attempt)).toDomain();
    }

}
