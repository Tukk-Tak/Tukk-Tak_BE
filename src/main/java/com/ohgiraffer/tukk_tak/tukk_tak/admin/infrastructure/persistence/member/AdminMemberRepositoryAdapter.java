package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.member;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminBusinessStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMember;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.member.AdminMemberPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.member.AdminMemberRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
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
    public AdminMemberPage findPage(String keyword, int page, int size, LocalDate today) {
        // 1. 회원 한 페이지를 읽는다 (검색어가 있으면 닉네임/이름/이메일 검색)
        PageRequest pageable = PageRequest.of(page, size);
        Page<AdminMemberRow> result = (keyword == null)
                ? jpaRepository.findPageAll(pageable)
                : jpaRepository.searchPage(toLikePattern(keyword), pageable);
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

        // 3. 승인 기록이 있는 회원과, 회원별 가장 최근 실패 상태를 한 번씩 읽는다
        Set<Long> approved = new HashSet<>(jpaRepository.findVerifiedMemberIds(memberIds));
        Map<Long, BusinessVerifyStatus> latestFail = new HashMap<>();
        for (AdminMemberAttemptRow row : jpaRepository.findLatestAttempts(memberIds)) {
            latestFail.put(row.memberId(), row.status());
        }

        // 4. 합쳐서 한 줄씩 만든다 (이용 중인 구독이 없으면 FREE)
        List<AdminMember> content = rows.stream()
                .map(r -> new AdminMember(r.id(), r.nickname(), r.name(), r.email(), r.loginType(), r.status(),
                        plans.getOrDefault(r.id(), PlanName.FREE),
                        resolveStatus(approved.contains(r.id()), latestFail.get(r.id())),
                        r.createdAt()))
                .toList();

        return new AdminMemberPage(content, result.getTotalElements());
    }

    // 승인 기록이 있으면 승인이 우선이다 (승인 뒤에 다른 번호로 실패해도 현재 인증은 그대로 유지되기 때문)
    private AdminBusinessStatus resolveStatus(boolean approved, BusinessVerifyStatus latestFail) {
        if (approved) {
            return AdminBusinessStatus.APPROVED;
        }
        if (latestFail == BusinessVerifyStatus.REJECTED) {
            return AdminBusinessStatus.REJECTED;
        }
        if (latestFail == BusinessVerifyStatus.ERROR) {
            return AdminBusinessStatus.ERROR;
        }
        return AdminBusinessStatus.NONE;
    }

    // 검색어의 % _ 가 와일드카드로 먹히지 않게 이스케이프하고 앞뒤에 %를 붙인다
    private String toLikePattern(String keyword) {
        String escaped = keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

}
