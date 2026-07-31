-- ============================================================
-- V5: daily_tasks persistence support
-- Adds description (for UI display) and sort_order (deterministic order).
-- Additive only - no type changes.
-- ============================================================

ALTER TABLE daily_tasks
    ADD COLUMN IF NOT EXISTS description VARCHAR(500) NOT NULL DEFAULT '',
    ADD COLUMN IF NOT EXISTS sort_order   INTEGER     NOT NULL DEFAULT 0;
