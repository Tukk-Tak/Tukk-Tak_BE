CREATE TABLE business_verification_attempt (
                                               id              BIGINT       NOT NULL AUTO_INCREMENT,
                                               member_id       BIGINT       NOT NULL,
                                               business_number VARCHAR(20)  NOT NULL,
                                               status          VARCHAR(20)  NOT NULL,   -- REJECTED, ERROR
                                               fail_reason     VARCHAR(20)  NOT NULL,   -- MISMATCH, CLOSED, API_ERROR
                                               attempted_at    DATETIME     NOT NULL,
                                               PRIMARY KEY (id),
                                               KEY idx_bva_member (member_id, attempted_at),
                                               CONSTRAINT fk_bva_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;