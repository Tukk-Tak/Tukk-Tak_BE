package com.ohgiraffer.tukk_tak.tukk_tak.admin.infrastructure.persistence.business;

import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerification;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.model.business.AdminBusinessVerificationPage;
import com.ohgiraffer.tukk_tak.tukk_tak.admin.domain.repository.business.AdminBusinessVerificationRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerificationFailReason;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.BusinessVerifyStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.member.domain.model.VerifyMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * comment.
 *  AdminBusinessVerificationRepository 포트의 구현체
 *  승인(business_verification)과 반려/오류(business_verification_attempt)는 테이블이 달라
 *  JPQL로는 합칠 수 없어서 UNION ALL 네이티브 쿼리로 읽고, 검색과 페이지 나누기는 합친 결과 위에서 한다.
 * */

@Repository
@RequiredArgsConstructor
public class AdminBusinessVerificationRepositoryAdapter implements AdminBusinessVerificationRepository {

    // 두 테이블의 정렬 규칙(collation)이 달라 UNION이 실패하므로, 양쪽에 있는 문자열 열에 같은 규칙을 지정한다
    // (source: 1 승인, 2 실패. 정렬 순서를 고정하려고 둔다)
    private static final String UNION_SQL = """
            select b.id as id, b.member_id as member_id, m.nickname as nickname, m.name as name,
                   b.business_number collate utf8mb4_unicode_ci as business_number,
                   b.ceo_name as ceo_name, b.open_date as open_date,
                   b.verify_method as verify_method, b.status collate utf8mb4_unicode_ci as status,
                   null as fail_reason, b.verified_at as occurred_at, 1 as source
              from business_verification b join member m on m.id = b.member_id
            union all
            select a.id, a.member_id, m.nickname, m.name,
                   a.business_number collate utf8mb4_unicode_ci, null, null, null,
                   a.status collate utf8mb4_unicode_ci, a.fail_reason, a.attempted_at, 2
              from business_verification_attempt a join member m on m.id = a.member_id
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public AdminBusinessVerificationPage findPage(String keyword, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        String where = buildWhere(keyword, params);

        // 1. 한 페이지를 읽는다 (최신순, 같은 시각이면 승인 먼저, id 큰 순)
        Map<String, Object> listParams = new HashMap<>(params);
        listParams.put("limit", size);
        listParams.put("offset", (long) page * size);
        List<AdminBusinessVerification> content = jdbcTemplate.query(
                "select * from (" + UNION_SQL + ") t" + where
                        + " order by t.occurred_at desc, t.source asc, t.id desc limit :limit offset :offset",
                listParams, this::mapRow);

        // 2. 전체 건수를 센다
        Long total = jdbcTemplate.queryForObject(
                "select count(*) from (" + UNION_SQL + ") t" + where, params, Long.class);

        return new AdminBusinessVerificationPage(content, total == null ? 0 : total);
    }

    // 검색어가 있으면 닉네임, 이름, 사업자번호에서 찾는다 (사업자번호는 입력에서 숫자만 뽑아 비교한다)
    private String buildWhere(String keyword, Map<String, Object> params) {
        if (keyword == null) {
            return "";
        }
        params.put("pattern", "%" + keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%");
        StringBuilder where = new StringBuilder(
                " where t.nickname like :pattern escape '!' or t.name like :pattern escape '!'");
        // 숫자와 구분자(-, 공백)로만 된 검색어일 때만 사업자번호에서도 찾는다
        if (keyword.matches("[0-9\\-\\s]+")) {
            String digits = keyword.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                params.put("numberPattern", "%" + digits + "%");
                where.append(" or t.business_number like :numberPattern");
            }
        }
        return where.toString();
    }

    private AdminBusinessVerification mapRow(ResultSet rs, int rowNum) throws SQLException {
        String verifyMethod = rs.getString("verify_method");
        String failReason = rs.getString("fail_reason");

        return new AdminBusinessVerification(
                rs.getLong("id"), rs.getLong("member_id"), rs.getString("nickname"), rs.getString("name"),
                rs.getString("business_number"), rs.getString("ceo_name"),
                rs.getObject("open_date", LocalDate.class),
                verifyMethod == null ? null : VerifyMethod.valueOf(verifyMethod),
                BusinessVerifyStatus.valueOf(rs.getString("status")),
                failReason == null ? null : BusinessVerificationFailReason.valueOf(failReason),
                rs.getObject("occurred_at", LocalDateTime.class));
    }

}
