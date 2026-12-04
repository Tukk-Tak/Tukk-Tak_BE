package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.Role;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.MemberJpaEntity;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/*
 * comment.
 *  관리자 회원 조회용 Spring Data JPA 인터페이스
 *  플랜과 사업자 인증 여부는 한 페이지의 회원 ID를 IN으로 묶어 한 번씩만 읽는다. (N+1 없음)
 * */

public interface AdminMemberJpaRepository extends JpaRepository<MemberJpaEntity, Long> {

    // 해당 권한의 회원을 가입 최신순으로 한 페이지 읽는다 (탈퇴 회원도 포함)
    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member.AdminMemberRow("
            + "m.id, m.nickname, m.name, m.email, m.loginType, m.status, m.createdAt) "
            + "from MemberJpaEntity m where m.role = :role "
            + "order by m.createdAt desc, m.id desc",
            countQuery = "select count(m) from MemberJpaEntity m where m.role = :role")
    Page<AdminMemberRow> findPageByRole(@Param("role") Role role, Pageable pageable);

    // 지정한 회원들의 오늘 이용 중인 구독 플랜 (한 회원에 여러 개일 수 있어 높은 플랜은 어댑터가 고른다)
    @Query("select new com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member.AdminMemberPlanRow("
            + "s.memberId, s.planName) "
            + "from SubscriptionJpaEntity s "
            + "where s.memberId in :memberIds and s.status = :status "
            + "and s.startDate <= :today and s.endDate >= :today")
    List<AdminMemberPlanRow> findInUsePlans(@Param("memberIds") List<Long> memberIds,
                                            @Param("status") SubscriptionStatus status,
                                            @Param("today") LocalDate today);

    // 지정한 회원들 중 사업자 인증 내역이 있는 회원 ID (인증 완료만 저장되므로 내역이 있으면 인증된 회원임)
    @Query("select distinct b.memberId from BusinessVerificationJpaEntity b "
            + "where b.memberId in :memberIds")
    List<Long> findVerifiedMemberIds(@Param("memberIds") List<Long> memberIds);

}
