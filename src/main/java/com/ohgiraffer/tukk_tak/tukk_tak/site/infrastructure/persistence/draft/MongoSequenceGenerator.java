package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.persistence.draft;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/*
 *  notification의 target_id가 정수형인데
 *  AiDraft의 id는 Mongo ObjectId(문자열)라서 알림에 못 담음 !!
 *
 * -> 몽고 DB의 id를 숫자로 바꿈
 *  근데 Mongo에는 자동 증가 id가 없어서 이름별 카운터 문서를 두고 $inc로 다음 번호를 받음
 *  번호를 받고 저장이 실패하면 번호가 비지만 id는 유일하기만 하면 되므로 문제없다.
 * */

@Component
@RequiredArgsConstructor
public class MongoSequenceGenerator {

    private final MongoTemplate mongoTemplate;

    public long next(String name) {
        Sequence sequence = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(name)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Sequence.class);
        return sequence.getSeq();
    }

    @Getter
    @Document(collection = "sequence")
    static class Sequence {
        @Id
        private String id;
        private long seq;
    }
}
