package com.fitmind.memory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Synthesized memory context for Agent consumption.
 *
 * This is the curated view the Agent actually sees - not raw database rows.
 * Each ContextType produces a different slice tailored to the Agent task.
 */
public record MemoryContext(
        UUID userId,
        ContextType contextType,
        Instant builtAt,
        MemoryProfile profile,
        List<MemoryEntry> relevantMemories,
        List<RiskFlag> activeRisks,
        List<StrategyInsight> effectiveStrategies,
        List<BehavioralPattern> patterns,
        Map<String, String> metrics
) {
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private UUID userId;
        private ContextType contextType;
        private Instant builtAt = Instant.now();
        private MemoryProfile profile;
        private List<MemoryEntry> relevantMemories = List.of();
        private List<RiskFlag> activeRisks = List.of();
        private List<StrategyInsight> effectiveStrategies = List.of();
        private List<BehavioralPattern> patterns = List.of();
        private Map<String, String> metrics = Map.of();

        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder contextType(ContextType contextType) { this.contextType = contextType; return this; }
        public Builder profile(MemoryProfile profile) { this.profile = profile; return this; }
        public Builder relevantMemories(List<MemoryEntry> relevantMemories) { this.relevantMemories = relevantMemories; return this; }
        public Builder activeRisks(List<RiskFlag> activeRisks) { this.activeRisks = activeRisks; return this; }
        public Builder effectiveStrategies(List<StrategyInsight> effectiveStrategies) { this.effectiveStrategies = effectiveStrategies; return this; }
        public Builder patterns(List<BehavioralPattern> patterns) { this.patterns = patterns; return this; }
        public Builder metrics(Map<String, String> metrics) { this.metrics = metrics; return this; }

        public MemoryContext build() {
            return new MemoryContext(userId, contextType, builtAt, profile,
                    relevantMemories, activeRisks, effectiveStrategies, patterns, metrics);
        }
    }
}

/**
 * Stable, verified user profile facts.
 * Synthesized from PROFILE-type memories and current-state snapshots.
 */
record MemoryProfile(int heightCm, BigDecimal currentWeightKg, String occupation,
                     String primaryGoal, int currentStreakDays,
                     List<String> preferences, List<String> riskFlags) {}

/**
 * A safety consideration the Agent must respect.
 */
record RiskFlag(String description, double confidence, String source, Instant identifiedAt) {}

/**
 * A strategy that has proven effective or ineffective.
 */
record StrategyInsight(String description, boolean effective, double confidence,
                       String evidenceSummary, Instant lastConfirmedAt) {}

/**
 * An inferred behavioral pattern noticed across multiple observations.
 */
record BehavioralPattern(String description, double confidence, String evidenceSummary,
                         String suggestedAction, Instant firstObservedAt, Instant lastObservedAt) {}
