-- 만료 스케줄러(status = ACTIVE and end_date < 오늘)와 만료 임박 알림(end_date = 특정일)이 같이 쓴다
CREATE INDEX idx_subscription_status_end_date ON subscription (status, end_date);