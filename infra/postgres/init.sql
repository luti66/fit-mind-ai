-- ============================================================
-- FitMind AI - first-boot database initialization
-- Generated from Flyway migrations V1..V6 (idempotent).
-- Flyway will re-apply these on backend start; every statement
-- uses IF NOT EXISTS / WHERE NOT EXISTS so this is safe.
-- ============================================================

-- >>> V1__init.sql <<<
create table if not exists users (
    id uuid primary key,
    email varchar(255) unique,
    display_name varchar(120),
    timezone varchar(64),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create table if not exists user_profiles (
    id uuid primary key,
    user_id uuid not null references users(id),
    height_cm int not null,
    initial_weight_kg numeric(6,2) not null,
    occupation varchar(120),
    primary_goal varchar(120),
    preferences jsonb not null default '{}',
    risk_flags jsonb not null default '{}'
);

create table if not exists body_metrics (
    id uuid primary key,
    user_id uuid not null references users(id),
    recorded_date date not null,
    weight_kg numeric(6,2) not null,
    body_fat_percent numeric(5,2),
    waist_cm numeric(6,2),
    bmi numeric(5,2),
    source varchar(60) not null default 'manual'
);

create table if not exists daily_tasks (
    id uuid primary key,
    user_id uuid not null references users(id),
    task_date date not null,
    title varchar(160) not null,
    task_type varchar(60) not null,
    difficulty int not null,
    status varchar(40) not null,
    metadata jsonb not null default '{}'
);

create table if not exists agent_memories (
    id uuid primary key,
    user_id uuid not null references users(id),
    memory_type varchar(80) not null,
    content text not null,
    importance numeric(4,2) not null default 0.5,
    source varchar(80) not null,
    created_at timestamp not null default now()
);

create table if not exists reports (
    id uuid primary key,
    user_id uuid not null references users(id),
    report_type varchar(40) not null,
    period_start date not null,
    period_end date not null,
    content_md text not null,
    file_url varchar(500)
);

-- >>> V2__enhance_memory.sql <<<
-- ============================================================
-- V2: Enhance agent_memories for a real memory system
-- Adds: confidence, tags, metadata, expires_at,
--       last_accessed_at, access_count, type_context
-- ============================================================

-- 1. Add new columns to agent_memories
ALTER TABLE agent_memories
    ADD COLUMN IF NOT EXISTS confidence  NUMERIC(4,2) NOT NULL DEFAULT 0.5,
    ADD COLUMN IF NOT EXISTS tags        JSONB        NOT NULL DEFAULT '[]',
    ADD COLUMN IF NOT EXISTS metadata    JSONB        NOT NULL DEFAULT '{}',
    ADD COLUMN IF NOT EXISTS expires_at  TIMESTAMP,
    ADD COLUMN IF NOT EXISTS last_accessed_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN IF NOT EXISTS access_count      INTEGER  NOT NULL DEFAULT 0;

-- 2. Add type_context for more granular grouping within memory types
--    e.g. memory_type='behavioral_pattern' + type_context='exercise_skip'
    ALTER TABLE agent_memories
        ADD COLUMN IF NOT EXISTS type_context VARCHAR(80);

-- 3. Drop the old single-type index, create targeted composite indexes
DROP INDEX IF EXISTS idx_memories_user_type;

CREATE INDEX idx_memories_lookup
    ON agent_memories (user_id, memory_type, importance DESC);

CREATE INDEX idx_memories_context
    ON agent_memories (user_id, type_context, importance DESC);

CREATE INDEX idx_memories_recency
    ON agent_memories (user_id, created_at DESC);

CREATE INDEX idx_memories_importance
    ON agent_memories (user_id, importance DESC, confidence DESC);

CREATE INDEX idx_memories_tags
    ON agent_memories USING GIN (tags);

CREATE INDEX idx_memories_expires
    ON agent_memories (expires_at)
    WHERE expires_at IS NOT NULL;

-- >>> V3__weekly_reports.sql <<<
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

-- >>> V4__seed_demo_user.sql <<<
-- ============================================================
-- V4: Seed the demo user required by agent_memories FK.
-- Idempotent: does nothing if the user already exists.
-- ============================================================

INSERT INTO users (id, display_name, timezone, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000001', 'Demo User', 'Asia/Shanghai', now(), now())
ON CONFLICT (id) DO NOTHING;

-- >>> V5__daily_tasks_persistence.sql <<<
-- ============================================================
-- V5: daily_tasks persistence support
-- Adds description (for UI display) and sort_order (deterministic order).
-- Additive only - no type changes.
-- ============================================================

ALTER TABLE daily_tasks
    ADD COLUMN IF NOT EXISTS description VARCHAR(500) NOT NULL DEFAULT '',
    ADD COLUMN IF NOT EXISTS sort_order   INTEGER     NOT NULL DEFAULT 0;

-- >>> V6__seed_user_data.sql <<<
-- ============================================================
-- V6: Seed real user data for the demo user so the Agent context
-- is fully database-driven (no hardcoded demo service data).
-- Additive only; idempotent guards via WHERE NOT EXISTS.
-- ============================================================

INSERT INTO user_profiles (id, user_id, height_cm, initial_weight_kg, occupation, primary_goal, preferences, risk_flags)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', 174, 135.00, 'Java Developer', '减脂与运动习惯养成',
       '{"prefers_short_tasks":true,"low_pressure":true}'::jsonb,
       '{"avoid_high_impact":true}'::jsonb
WHERE NOT EXISTS (SELECT 1 FROM user_profiles WHERE user_id = '00000000-0000-0000-0000-000000000001');

INSERT INTO body_metrics (id, user_id, recorded_date, weight_kg, bmi, source)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', CURRENT_DATE - n, w,
       ROUND(w / (1.74 * 1.74), 1), 'seed'
FROM (VALUES (6, 135.8), (5, 135.4), (4, 135.1), (3, 135.3), (2, 134.9), (1, 134.7), (0, 135.0)) AS t(n, w)
WHERE NOT EXISTS (SELECT 1 FROM body_metrics WHERE user_id = '00000000-0000-0000-0000-000000000001');

INSERT INTO weekly_reports (id, user_id, period_start, period_end, week_number, assessment, consistency, avg_completion, headline, report_md, patterns_json, metrics_json)
SELECT gen_random_uuid(), '00000000-0000-0000-0000-000000000001', CURRENT_DATE - 7, CURRENT_DATE - 1, 30,
       'on_track', 0.85, 55.0, 'On track',
       E'# Weekly Report\n\n## 周报\n稳定推进。', '[]'::jsonb, '[]'::jsonb
WHERE NOT EXISTS (SELECT 1 FROM weekly_reports WHERE user_id = '00000000-0000-0000-0000-000000000001');

