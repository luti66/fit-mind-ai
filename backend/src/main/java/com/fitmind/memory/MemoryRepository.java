package com.fitmind.memory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MemoryRepository extends JpaRepository<MemoryEntry, UUID> {

    // --- Standard queries ---

    List<MemoryEntry> findByUserIdAndMemoryTypeOrderByImportanceDesc(
            UUID userId, MemoryType memoryType);

    List<MemoryEntry> findByUserIdAndMemoryTypeOrderByCreatedAtDesc(
            UUID userId, MemoryType memoryType);

    List<MemoryEntry> findByUserIdOrderByImportanceDesc(UUID userId);

    // --- By type context (granular grouping) ---

    List<MemoryEntry> findByUserIdAndTypeContextOrderByCreatedAtDesc(
            UUID userId, String typeContext);

    // --- Importance-based ---

    List<MemoryEntry> findByUserIdAndMemoryTypeAndImportanceGreaterThanEqualOrderByImportanceDesc(
            UUID userId, MemoryType memoryType, java.math.BigDecimal minImportance);

    // --- Time range ---

    List<MemoryEntry> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            UUID userId, Instant since, Instant until);

    // --- Maintenance ---

    long countByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM MemoryEntry m WHERE m.expiresAt IS NOT NULL AND m.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM MemoryEntry m WHERE m.userId = :userId")
    int deleteByUserId(@Param("userId") UUID userId);

    // --- Raw SQL for complex queries ---

    @Query(value = "\nSELECT * FROM agent_memories\nWHERE user_id = :userId\nAND (:memoryType IS NULL OR memory_type = :memoryType)\nAND (:minImportance IS NULL OR importance >= CAST(:minImportance AS numeric))\nAND (:minConfidence IS NULL OR confidence >= CAST(:minConfidence AS numeric))\nAND (expires_at IS NULL OR expires_at > NOW())\nORDER BY importance DESC, confidence DESC\nLIMIT :limit\n", nativeQuery = true)
    List<MemoryEntry> findRelevant(
            @Param("userId") UUID userId,
            @Param("memoryType") String memoryType,
            @Param("minImportance") java.math.BigDecimal minImportance,
            @Param("minConfidence") java.math.BigDecimal minConfidence,
            @Param("limit") int limit
    );
}
