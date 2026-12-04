package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence.BusinessVerificationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/*
 * comment.
 *  관리자 사업자 인증 조회용 Spring Data JPA 인터페이스 (인증 내역과 회원을 한 번에 조인)
 * */

public interface AdminBusinessVerificationJpaRepository extends JpaRepository<BusinessVerificationJpaEntity, Long> {

    // 인증 내역과 회원을 한 번의 조인으로 읽어 한 줄(AdminBusinessVerification)로 바로 만든다 (N+1 없음)
    @Query(value = "select new com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification("
            + "b.id, m.id, m.nickname, m.name, b.businessNumber, b.ceoName, b.openDate, "
            + "b.verifyMethod, b.status, b.verifiedAt) "
            + "from BusinessVerificationJpaEntity b, MemberJpaEntity m "
            + "where b.memberId = m.id "
            + "order by b.verifiedAt desc, b.id desc",
            countQuery = "select count(b) from BusinessVerificationJpaEntity b, MemberJpaEntity m "
                    + "where b.memberId = m.id")
    Page<AdminBusinessVerification> findAllHistory(Pageable pageable);

}
