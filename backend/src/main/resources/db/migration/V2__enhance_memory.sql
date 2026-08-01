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
