package com.fitmind.memory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Query object for flexible memory retrieval.
 *
 * All fields are optional - null/empty fields are ignored by the caller.
 */
public record MemoryQuery(
        UUID userId,
        MemoryType memoryType,
        String typeContext,
        List<String> tags,
        Instant since,
        Instant until,
        Double minImportance,
        Double minConfidence,
        String source,
        int limit,
        SortField sortField,
        SortDirection sortDirection
) {
    public static Builder builder() { return new Builder(); }

    public enum SortField { CREATED_AT, IMPORTANCE, CONFIDENCE, LAST_ACCESSED }
    public enum SortDirection { ASC, DESC }

    public static class Builder {
        private UUID userId;
        private MemoryType memoryType;
        private String typeContext;
        private List<String> tags;
        private Instant since;
        private Instant until;
        private Double minImportance;
        private Double minConfidence;
        private String source;
        private int limit = 50;
        private SortField sortField = SortField.CREATED_AT;
        private SortDirection sortDirection = SortDirection.DESC;

        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder memoryType(MemoryType memoryType) { this.memoryType = memoryType; return this; }
        public Builder typeContext(String typeContext) { this.typeContext = typeContext; return this; }
        public Builder tags(List<String> tags) { this.tags = tags; return this; }
        public Builder since(Instant since) { this.since = since; return this; }
        public Builder until(Instant until) { this.until = until; return this; }
        public Builder minImportance(Double minImportance) { this.minImportance = minImportance; return this; }
        public Builder minConfidence(Double minConfidence) { this.minConfidence = minConfidence; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder limit(int limit) { this.limit = limit; return this; }
        public Builder sortField(SortField sortField) { this.sortField = sortField; return this; }
        public Builder sortDirection(SortDirection sortDirection) { this.sortDirection = sortDirection; return this; }

        public MemoryQuery build() {
            if (userId == null) throw new IllegalStateException("userId is required");
            return new MemoryQuery(userId, memoryType, typeContext, tags, since, until,
                    minImportance, minConfidence, source, limit, sortField, sortDirection);
        }
    }
}
