package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.dashboard;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsagePoint;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence.AiUsageDailyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  관리자 AI 사용 횟수 조회용 Spring Data JPA 인터페이스 (ai_usage_daily를 읽기만 한다)
 *  기본키(usage_date) 범위 조회라 별도 인덱스가 필요 없다.
 * */

public interface AdminAiUsageJpaRepository extends JpaRepository<AiUsageDailyJpaEntity, LocalDate> {

    // 기간(시작일 이상, 종료일 이하)의 기록을 날짜순으로 읽는다
    @Query("select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.dashboard.AdminAiUsagePoint("
            + "a.usageDate, a.usageCount) "
            + "from AiUsageDailyJpaEntity a "
            + "where a.usageDate >= :from and a.usageDate <= :to "
            + "order by a.usageDate")
    List<AdminAiUsagePoint> findBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // 가장 오래된 기록의 날짜 (기록이 없으면 비어 있다)
    @Query("select min(a.usageDate) from AiUsageDailyJpaEntity a")
    Optional<LocalDate> findEarliestDate();

}
