package com.fitmind.memory;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Core JPA entity for Agent memory.
 *
 * Design rationale:
 * - importance + confidence form a compound reliability signal.
 *   importance decays over time; confidence is set at write time.
 *   A memory with high importance but low confidence is "likely true but unverified".
 * - tags are a JSONB array for flexible ad-hoc categorization beyond MemoryType.
 *   e.g. ["knee_pain", "work_stress", "holiday_pattern"]
 * - metadata is a JSONB object for extensible payload without schema migration.
 * - expires_at allows time-bounded memories ("user is on vacation until Aug 1").
 * - last_accessed_at + access_count enable LRU-aware decay and pruning.
 */
@Entity
@Table(name = "agent_memories")
public class MemoryEntry {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "memory_type", nullable = false, length = 50)
    private MemoryType memoryType;

    @Column(name = "type_context", length = 80)
    private String typeContext;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "importance", nullable = false, precision = 4, scale = 2)
    private BigDecimal importance;

    @Column(name = "confidence", nullable = false, precision = 4, scale = 2)
    private BigDecimal confidence;

    @Column(name = "source", nullable = false, length = 50)
    private String source;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "JSONB")
    private String tagsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadataJson;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_accessed_at", nullable = false)
    private Instant lastAccessedAt;

    @Column(name = "access_count", nullable = false)
    private int accessCount;

    protected MemoryEntry() {}

    private MemoryEntry(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.userId = builder.userId;
        this.memoryType = builder.memoryType;
        this.typeContext = builder.typeContext;
        this.content = builder.content;
        this.importance = BigDecimal.valueOf(clamp(builder.importance, 0.0, 1.0));
        this.confidence = BigDecimal.valueOf(clamp(builder.confidence, 0.0, 1.0));
        this.source = builder.source;
        this.tagsJson = builder.tagsJson;
        this.metadataJson = builder.metadataJson;
        this.expiresAt = builder.expiresAt;
        this.createdAt = builder.createdAt != null ? builder.createdAt : Instant.now();
        this.lastAccessedAt = this.createdAt;
        this.accessCount = 0;
    }

    // --- Getters ---

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public MemoryType getMemoryType() { return memoryType; }
    public String getTypeContext() { return typeContext; }
    public String getContent() { return content; }
    public BigDecimal getImportance() { return importance; }
    public BigDecimal getConfidence() { return confidence; }
    public String getSource() { return source; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastAccessedAt() { return lastAccessedAt; }
    public int getAccessCount() { return accessCount; }

    public double importanceDouble() { return importance.doubleValue(); }
    public double confidenceDouble() { return confidence.doubleValue(); }

    // --- Domain methods ---

    public void recordAccess() {
        this.lastAccessedAt = Instant.now();
        this.accessCount++;
    }

    public void adjustImportance(double delta) {
        double updated = clamp(this.importance.doubleValue() + delta, 0.0, 1.0);
        this.importance = BigDecimal.valueOf(updated);
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    // --- Builder ---

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private UUID id;
        private UUID userId;
        private MemoryType memoryType;
        private String typeContext;
        private String content;
        private double importance;
        private double confidence;
        private String source;
        private String tagsJson;
        private String metadataJson;
        private Instant expiresAt;
        private Instant createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder memoryType(MemoryType memoryType) { this.memoryType = memoryType; return this; }
        public Builder typeContext(String typeContext) { this.typeContext = typeContext; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder importance(double importance) { this.importance = importance; return this; }
        public Builder confidence(double confidence) { this.confidence = confidence; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder tags(List<String> tags) {
            this.tagsJson = toJsonArray(tags);
            return this;
        }
        public Builder metadata(Map<String, Object> metadata) {
            this.metadataJson = toJsonObject(metadata);
            return this;
        }
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public MemoryEntry build() {
            if (userId == null) throw new IllegalStateException("userId is required");
            if (memoryType == null) throw new IllegalStateException("memoryType is required");
            if (content == null || content.isBlank()) throw new IllegalStateException("content is required");
            if (source == null || source.isBlank()) throw new IllegalStateException("source is required");
            return new MemoryEntry(this);
        }
    }

    // --- JSON helpers ---

    private static String toJsonArray(List<String> items) {
        if (items == null || items.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escapeJson(items.get(i))).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public List<String> getTags() {
        if (tagsJson == null || tagsJson.isBlank() || tagsJson.equals("[]")) return java.util.Collections.emptyList();
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(tagsJson, List.class);
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getMetadata() {
        if (metadataJson == null || metadataJson.isBlank() || metadataJson.equals("{}")) return new java.util.HashMap() {{ ; }};
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(metadataJson, Map.class);
        } catch (Exception e) {
            return new java.util.HashMap() {{ ; }};
        }
    }

    private static String toJsonObject(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return "{}";
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
