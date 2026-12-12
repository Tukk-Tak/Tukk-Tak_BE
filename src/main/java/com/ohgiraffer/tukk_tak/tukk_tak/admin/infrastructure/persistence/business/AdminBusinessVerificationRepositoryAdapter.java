package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationCounts;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business.AdminBusinessVerificationRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationFailReason;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.VerifyMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  AdminBusinessVerificationRepository 포트의 구현체
 *  승인(business_verification)과 반려/오류(business_verification_attempt)는 테이블이 달라
 *  JPQL로는 합칠 수 없어서 네이티브 쿼리로 읽고, 검색과 페이지 나누기는 읽은 결과 위에서 한다.
 *  상태를 지정하면 필요한 테이블만 읽고, 지정하지 않으면 UNION ALL로 합친다.
 * */

@Repository
@RequiredArgsConstructor
public class AdminBusinessVerificationRepositoryAdapter implements AdminBusinessVerificationRepository {

    // 승인 쪽 SELECT (source 1)
    // 두 테이블의 정렬 규칙(collation)이 달라 UNION이 실패하므로, 문자열 열에는 같은 규칙을 지정한다
    private static final String APPROVED_SELECT = """
            select b.id as id, b.member_id as member_id, m.nickname as nickname, m.name as name,
                   b.business_number collate utf8mb4_unicode_ci as business_number,
                   b.ceo_name as ceo_name, b.open_date as open_date,
                   b.verify_method as verify_method, b.status collate utf8mb4_unicode_ci as status,
                   null as fail_reason, b.verified_at as occurred_at, 1 as source
              from business_verification b join member m on m.id = b.member_id
            """;

    // 반려/오류 쪽 SELECT (source 2). 혼자 쓰일 때도 열 이름이 맞도록 별칭을 모두 준다
    private static final String ATTEMPT_SELECT = """
            select a.id as id, a.member_id as member_id, m.nickname as nickname, m.name as name,
                   a.business_number collate utf8mb4_unicode_ci as business_number,
                   null as ceo_name, null as open_date, null as verify_method,
                   a.status collate utf8mb4_unicode_ci as status,
                   a.fail_reason as fail_reason, a.attempted_at as occurred_at, 2 as source
              from business_verification_attempt a join member m on m.id = a.member_id
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public AdminBusinessVerificationPage findPage(String keyword, BusinessVerifyStatus status, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        String keywordCondition = buildKeywordCondition(keyword, params);

        // 1. 상태별 건수를 센다 (검색어만 반영하고 상태는 반영하지 않아서, 탭을 눌러도 숫자가 안 바뀐다)
        AdminBusinessVerificationCounts counts = countByStatus(keywordCondition, params);

        // 2. 지금 조건(검색어 + 상태)에 맞는 전체 건수는 위 건수에서 꺼낸다 (따로 세지 않는다)
        long totalElements = countOf(counts, status);
        if (totalElements == 0) {
            return new AdminBusinessVerificationPage(List.of(), 0, counts);
        }

        // 3. 한 페이지를 읽는다 (최신순, 같은 시각이면 승인 먼저, id 큰 순)
        Map<String, Object> listParams = new HashMap<>(params);
        String where = buildWhere(keywordCondition, status, listParams);
        listParams.put("limit", size);
        listParams.put("offset", (long) page * size);
        List<AdminBusinessVerification> content = jdbcTemplate.query(
                "select * from (" + source(status) + ") t" + where
                        + " order by t.occurred_at desc, t.source asc, t.id desc limit :limit offset :offset",
                listParams, this::mapRow);

        return new AdminBusinessVerificationPage(content, totalElements, counts);
    }

    // 상태별 건수를 한 번에 센다 (검색어 조건만 건다)
    private AdminBusinessVerificationCounts countByStatus(String keywordCondition, Map<String, Object> params) {
        String where = keywordCondition.isEmpty() ? "" : " where " + keywordCondition;
        Map<String, Long> byStatus = new HashMap<>();
        jdbcTemplate.query(
                "select t.status as status, count(*) as cnt from (" + source(null) + ") t" + where
                        + " group by t.status",
                params, rs -> {
                    byStatus.put(rs.getString("status"), rs.getLong("cnt"));
                });

        long approved = byStatus.getOrDefault(BusinessVerifyStatus.APPROVED.name(), 0L);
        long rejected = byStatus.getOrDefault(BusinessVerifyStatus.REJECTED.name(), 0L);
        long error = byStatus.getOrDefault(BusinessVerifyStatus.ERROR.name(), 0L);
        // 전체는 상태 값에 상관없이 읽히는 모든 행의 합이다 (목록의 전체와 어긋나지 않게)
        long total = byStatus.values().stream().mapToLong(Long::longValue).sum();
        return new AdminBusinessVerificationCounts(total, approved, rejected, error);
    }

    // 지금 조건에 해당하는 건수 (status가 없으면 전체)
    private long countOf(AdminBusinessVerificationCounts counts, BusinessVerifyStatus status) {
        if (status == null) {
            return counts.total();
        }
        return switch (status) {
            case APPROVED -> counts.approved();
            case REJECTED -> counts.rejected();
            case ERROR -> counts.error();
            default -> 0;
        };
    }

    // 읽을 대상: 전체는 두 SELECT를 합치고, 승인은 승인만, 반려/오류는 시도 기록만 읽는다
    private String source(BusinessVerifyStatus status) {
        if (status == null) {
            return APPROVED_SELECT + " union all " + ATTEMPT_SELECT;
        }
        return status == BusinessVerifyStatus.APPROVED ? APPROVED_SELECT : ATTEMPT_SELECT;
    }

    // 검색어가 있으면 닉네임, 이름, 사업자번호에서 찾는 조건을 만든다 (없으면 빈 문자열). 사업자번호는 입력에서 숫자만 뽑아 비교한다
    private String buildKeywordCondition(String keyword, Map<String, Object> params) {
        if (keyword == null) {
            return "";
        }
        params.put("pattern", "%" + keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%");
        StringBuilder condition = new StringBuilder(
                "(t.nickname like :pattern escape '!' or t.name like :pattern escape '!'");
        // 숫자와 구분자(-, 공백)로만 된 검색어일 때만 사업자번호에서도 찾는다
        if (keyword.matches("[0-9\\-\\s]+")) {
            String digits = keyword.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                params.put("numberPattern", "%" + digits + "%");
                condition.append(" or t.business_number like :numberPattern");
            }
        }
        return condition.append(")").toString();
    }

    // 목록 조회의 WHERE (검색어 조건과 상태 조건을 AND로 묶는다)
    private String buildWhere(String keywordCondition, BusinessVerifyStatus status, Map<String, Object> params) {
        List<String> conditions = new ArrayList<>();
        if (!keywordCondition.isEmpty()) {
            conditions.add(keywordCondition);
        }
        if (status != null) {
            params.put("status", status.name());
            conditions.add("t.status = :status");
        }
        return conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions);
    }

    private AdminBusinessVerification mapRow(ResultSet rs, int rowNum) throws SQLException {
        String verifyMethod = rs.getString("verify_method");
        String failReason = rs.getString("fail_reason");
        Date openDate = rs.getDate("open_date");

        return new AdminBusinessVerification(
                rs.getLong("id"), rs.getLong("member_id"), rs.getString("nickname"), rs.getString("name"),
                rs.getString("business_number"), rs.getString("ceo_name"),
                openDate == null ? null : openDate.toLocalDate(),
                verifyMethod == null ? null : VerifyMethod.valueOf(verifyMethod),
                BusinessVerifyStatus.valueOf(rs.getString("status")),
                failReason == null ? null : BusinessVerificationFailReason.valueOf(failReason),
                rs.getObject("occurred_at", LocalDateTime.class));
    }

}
