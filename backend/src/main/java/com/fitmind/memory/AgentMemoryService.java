package com.fitmind.memory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Agent Memory Service — the Agent's persistent knowledge about the user.
 *
 * This is not a CRUD wrapper. It's the cognitive layer between raw data and
 * what the Agent needs to know. Key responsibilities:
 *
 * 1. Store observations with proper importance/confidence signals
 * 2. Retrieve context-appropriate memory slices for different Agent tasks
 * 3. Synthesize isolated memories into a coherent MemoryContext
 * 4. Manage lifecycle: decay, compress, prune
 *
 * The "unit of consumption" is MemoryContext, not raw MemoryEntry rows.
 */
public interface AgentMemoryService {

    // ========================
    //  WRITE
    // ========================

    /**
     * Store a single observation.
     * @return the persisted MemoryEntry
     */
    MemoryEntry observe(UUID userId, MemoryType type, String content,
                        double importance, double confidence, String source);

    /**
     * Store an observation with tags and metadata for richer retrieval.
     */
    MemoryEntry observe(UUID userId, MemoryType type, String typeContext,
                        String content, double importance, double confidence,
                        String source, List<String> tags,
                        java.util.Map<String, Object> metadata);

    /**
     * Batch store multiple observations in one transaction.
     */
    void observeBatch(List<MemoryObservation> observations);

    // ========================
    //  READ
    // ========================

    /**
     * Build a synthesized memory context for a specific Agent task.
     * This is the primary read API — context-appropriate, not row-dump.
     */
    MemoryContext buildContext(UUID userId, ContextType contextType);

    /**
     * Flexible query for raw memory entries.
     * Use for admin, debug, or when buildContext() doesn't fit.
     */
    List<MemoryEntry> recall(MemoryQuery query);

    /**
     * Quick lookups by memory type, sorted by importance.
     */
    List<MemoryEntry> recallByType(UUID userId, MemoryType type, int limit);

    /**
     * Find a specific memory entry by ID.
     */
    Optional<MemoryEntry> findById(UUID memoryId);

    // ========================
    //  UPDATE / REINFORCE
    // ========================

    /**
     * Increase or decrease importance of a memory.
     * Called when a strategy succeeds (reinforce) or fails (weaken).
     */
    void adjustImportance(UUID memoryId, double delta);

    /**
     * Record that this memory was accessed.
     * Called by recall methods to track usage for decay decisions.
     */
    void recordAccess(UUID memoryId);

    // ========================
    //  MAINTENANCE
    // ========================

    /**
     * Decay importance of old, rarely-accessed memories.
     * High-importance memories decay slower.
     * Memories below a configurable floor get pruned.
     */
    int decayAndPrune(UUID userId);

    /**
     * Find similar memories and merge them into pattern-level summaries.
     * e.g. 5 "skipped Wednesday workout" entries → 1 "routine Wednesday skip" pattern.
     */
    int compress(UUID userId);

    /**
     * Remove all expired memories for all users.
     * Returns count of removed entries.
     */
    int purgeExpired();

    // ========================
    //  ADMIN
    // ========================

    long countByUser(UUID userId);
    void deleteAllForUser(UUID userId);
}
