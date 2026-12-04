package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMember;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMemberPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.member.AdminMemberRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.Role;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

/*
 * comment.
 *  AdminMemberRepository 포트의 구현체
 *  관리 대상은 사업자 회원(BUSINESS)이고, 관리자 계정은 목록에서 뺀다.
 * */

@Repository
@RequiredArgsConstructor
public class AdminMemberRepositoryAdapter implements AdminMemberRepository {

    private final AdminMemberJpaRepository jpaRepository;

    @Override
    public AdminMemberPage findPage(int page, int size, LocalDate today) {
        // 1. 회원 한 페이지를 읽는다
        Page<AdminMemberRow> result = jpaRepository.findPageByRole(Role.BUSINESS, PageRequest.of(page, size));
        List<AdminMemberRow> rows = result.getContent();
        if (rows.isEmpty()) {
            return new AdminMemberPage(List.of(), result.getTotalElements());
        }
        List<Long> memberIds = rows.stream().map(AdminMemberRow::id).toList();

        // 2. 이용 중인 플랜을 한 번에 읽는다 (여러 개면 높은 플랜을 고른다)
        Map<Long, PlanName> plans = new HashMap<>();
        for (AdminMemberPlanRow row : jpaRepository.findInUsePlans(memberIds, SubscriptionStatus.ACTIVE, today)) {
            plans.merge(row.memberId(), row.planName(), (a, b) -> a.compareTo(b) >= 0 ? a : b);
        }

        // 3. 사업자 인증을 마친 회원을 한 번에 읽는다
        Set<Long> verified = new HashSet<>(jpaRepository.findVerifiedMemberIds(memberIds));

        // 4. 합쳐서 한 줄씩 만든다 (이용 중인 구독이 없으면 FREE)
        List<AdminMember> content = rows.stream()
                .map(r -> new AdminMember(r.id(), r.nickname(), r.name(), r.email(), r.loginType(), r.status(),
                        plans.getOrDefault(r.id(), PlanName.FREE), verified.contains(r.id()), r.createdAt()))
                .toList();

        return new AdminMemberPage(content, result.getTotalElements());
    }


}
