package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationAttempt;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationFailReason;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*
 * comment.
 *  business_verification_attempt 테이블과 매핑되는 JPA 엔티티 (실패 기록 전용)
 *  수정하지 않는 기록이라 BaseTimeEntity를 상속하지 않는다.
 * */

@Entity
@Table(name = "business_verification_attempt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessVerificationAttemptJpaEntity {


    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "business_number", nullable = false, length = 20)
    private String businessNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BusinessVerifyStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "fail_reason", nullable = false, length = 20)
    private BusinessVerificationFailReason failReason;

    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt;

    private BusinessVerificationAttemptJpaEntity(BusinessVerificationAttempt a) {
        this.id = a.getId();
        this.memberId = a.getMemberId();
        this.businessNumber = a.getBusinessNumber();
        this.status = a.getStatus();
        this.failReason = a.getFailReason();
        this.attemptedAt = a.getAttemptedAt();
    }

    public static BusinessVerificationAttemptJpaEntity fromDomain(BusinessVerificationAttempt a) {
        return new BusinessVerificationAttemptJpaEntity(a);
    }

    public BusinessVerificationAttempt toDomain() {
        return new BusinessVerificationAttempt(id, memberId, businessNumber, status, failReason, attemptedAt);
    }
}
