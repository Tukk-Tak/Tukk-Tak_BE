package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsagePoint;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.dashboard.AdminAiUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  AdminAiUsageRepository 포트의 구현체
 * */

@Repository
@RequiredArgsConstructor
public class AdminAiUsageRepositoryAdapter implements AdminAiUsageRepository {

    private final AdminAiUsageJpaRepository jpaRepository;

    @Override
    public List<AdminAiUsagePoint> findBetween(LocalDate from, LocalDate to) {
        return jpaRepository.findBetween(from, to);
    }

    @Override
    public Optional<LocalDate> findEarliestDate() {
        return jpaRepository.findEarliestDate();
    }

}
