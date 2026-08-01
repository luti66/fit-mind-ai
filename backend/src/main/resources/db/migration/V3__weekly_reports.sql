-- ============================================================
-- V3: Add weekly report storage
-- Stores generated full reports for historical review.
-- ============================================================

CREATE TABLE IF NOT EXISTS weekly_reports (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL REFERENCES users(id),
    period_start    DATE NOT NULL,
    period_end      DATE NOT NULL,
    week_number     INTEGER NOT NULL,
    assessment      VARCHAR(40) NOT NULL,
    consistency     NUMERIC(4,2),
    avg_completion  NUMERIC(5,1),
    headline        VARCHAR(240),
    report_md       TEXT NOT NULL,
    patterns_json   JSONB NOT NULL DEFAULT '[]',
    metrics_json    JSONB NOT NULL DEFAULT '[]',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_weekly_reports_user_period
    ON weekly_reports (user_id, period_start DESC, period_end DESC);

CREATE INDEX idx_weekly_reports_week
    ON weekly_reports (user_id, week_number DESC);
