package com.ohgiraffer.tukk_tak.tukk_tak.subscription.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/*
 * comment.
 *  ai_usage_daily 테이블과 매핑되는 JPA 엔티티 (관리자 AI 사용 횟수 그래프용, 하루 전체 합계만 저장)
 *  값은 쿼리로만 올리고 내리므로 이 엔티티로 저장하지 않는다.
 * */

@Entity
@Table(name = "ai_usage_daily")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiUsageDailyJpaEntity {

    @Id
    @Column(name = "usage_date")
    private LocalDate usageDate;

    @Column(name = "usage_count", nullable = false)
    private int usageCount;

}
