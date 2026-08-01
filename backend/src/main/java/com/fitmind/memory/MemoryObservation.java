package com.fitmind.memory;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A single observation to be stored in memory.
 * Used in batch operations.
 */
public record MemoryObservation(
        UUID userId,
        MemoryType type,
        String typeContext,
        String content,
        double importance,
        double confidence,
        String source,
        List<String> tags,
        Map<String, Object> metadata,
        Instant expiresAt
) {}
