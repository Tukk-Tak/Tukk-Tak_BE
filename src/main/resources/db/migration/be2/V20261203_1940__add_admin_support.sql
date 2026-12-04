-- 배포 오류 사유
ALTER TABLE deployment ADD COLUMN fail_reason VARCHAR(255) NULL;

-- AI 사용 일별 집계 (관리자 그래프용, 전체 합계만 저장)
CREATE TABLE ai_usage_daily (
                                usage_date  DATE NOT NULL,
                                usage_count INT  NOT NULL DEFAULT 0,
                                PRIMARY KEY (usage_date)
);

-- 관리자 결제 내역(전체 최신순)과 월 매출 집계용
CREATE INDEX idx_payment_paid_at ON payment (paid_at);