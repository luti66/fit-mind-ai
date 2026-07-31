-- ============================================================
-- V4: Seed the demo user required by agent_memories FK.
-- Idempotent: does nothing if the user already exists.
-- ============================================================

INSERT INTO users (id, display_name, timezone, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000001', 'Demo User', 'Asia/Shanghai', now(), now())
ON CONFLICT (id) DO NOTHING;
