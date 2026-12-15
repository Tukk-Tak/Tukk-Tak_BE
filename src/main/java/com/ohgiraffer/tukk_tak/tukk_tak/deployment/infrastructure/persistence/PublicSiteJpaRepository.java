package com.ohgiraffer.tukk_tak.tukk_tak.deployment.infrastructure.persistence;

import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.MemberStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.site.SiteJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 * comment.
 *  공개 조회용 쿼리 (읽기 전용)
 *  사이트와 소유 회원을 한 번에 조인해서, 배포 중이고 소유자가 정상인 사이트 id만 가져온다.
 * */

public interface PublicSiteJpaRepository extends Repository<SiteJpaEntity, Long> {

    @Query("""
            select s.id
              from SiteJpaEntity s, MemberJpaEntity m
             where s.slug = :slug
               and s.status = :siteStatus
               and m.id = s.memberId
               and m.status = :memberStatus
            """)
    Optional<Long> findViewableSiteId(
            @Param("slug") String slug,
            @Param("siteStatus") SiteStatus siteStatus,
            @Param("memberStatus") MemberStatus memberStatus);

    // 회원이 해당 상태인지
    @Query("select count(m) > 0 from MemberJpaEntity m where m.id = :memberId and m.status = :status")
    boolean isMemberInStatus(@Param("memberId") Long memberId, @Param("status") MemberStatus status);

    // 해당 상태의 사이트를 가진 회원 id (중복 없이)
    @Query("select distinct s.memberId from SiteJpaEntity s where s.status = :siteStatus")
    List<Long> findMemberIdsBySiteStatus(@Param("siteStatus") SiteStatus siteStatus);

    // 공개해도 되는 사이트의 링크명과 배포 시각 (id 순, 페이지 단위)
    @Query(value = """
            select s.slug as slug, s.publishedAt as publishedAt
              from SiteJpaEntity s, MemberJpaEntity m
             where s.status = :siteStatus
               and s.slug is not null
               and m.id = s.memberId
               and m.status = :memberStatus
             order by s.id
            """,
            countQuery = """
            select count(s)
              from SiteJpaEntity s, MemberJpaEntity m
             where s.status = :siteStatus
               and s.slug is not null
               and m.id = s.memberId
               and m.status = :memberStatus
            """)
    Page<SlugRow> findViewableSlugs(
            @Param("siteStatus") SiteStatus siteStatus,
            @Param("memberStatus") MemberStatus memberStatus,
            Pageable pageable);

    // 링크명 조회 결과 한 줄 (쿼리의 별칭과 이름이 같은 읽기 전용 인터페이스)
    interface SlugRow {

        String getSlug();

        LocalDateTime getPublishedAt();

    }

}
