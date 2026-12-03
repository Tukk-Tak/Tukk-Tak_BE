package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

/*
 * comment.
 *  Spring Data JPA 인터페이스 (ai_usage_daily 테이블)
 *  증감은 한 번의 쿼리로 처리해서 동시에 호출해도 값이 어긋나지 않게 한다.
 * */

public interface AiUsageDailyJpaRepository extends JpaRepository<AiUsageDailyJpaEntity, LocalDate> {

    // 그 날짜 행이 없으면 1로 만들고, 있으면 +1 한다
    @Modifying(clearAutomatically = true)
    @Query(value = "insert into ai_usage_daily (usage_date, usage_count) values (:date, 1) "
            + "on duplicate key update usage_count = usage_count + 1", nativeQuery = true)
    int increase(@Param("date") LocalDate date);

    // 1 되돌린다 (0 아래로 내려가지 않게)
    @Modifying(clearAutomatically = true)
    @Query("update AiUsageDailyJpaEntity d set d.usageCount = d.usageCount - 1 "
            + "where d.usageDate = :date and d.usageCount > 0")
    int decrease(@Param("date") LocalDate date);

}
