package com.ohgiraffer.tukk_tak.tukk_tak.member.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  Spring Data JPA 인터페이스 (member 테이블 조회/저장)
 * */

public interface MemberJpaRepository extends JpaRepository<MemberJpaEntity, Long> {

    Optional<MemberJpaEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByNickname(String nickname);

    // 회원 행 잠금 - 사이트 저장 동시성 제어를 위함
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MemberJpaEntity m where m.id = :memberId")
    Optional<MemberJpaEntity> findByIdForUpdate(@Param("memberId") Long memberId);

    @Query("SELECT m.id FROM MemberJpaEntity m WHERE m.status = :status")
    List<Long> findIdsByStatus(@Param("status") MemberStatus status);
}
