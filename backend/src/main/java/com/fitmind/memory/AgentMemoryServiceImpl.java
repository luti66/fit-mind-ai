package com.fitmind.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core implementation of AgentMemoryService.
 *
 * Design principles:
 * 1. buildContext() is the primary read path 鈥?not raw querying
 * 2. Importance is the retention signal; decay is time-aware + access-aware
 * 3. ContextType selects what slice of memory to synthesize
 * 4. All writes record access time for decay tracking
 */
@Service
@Transactional
public class AgentMemoryServiceImpl implements AgentMemoryService {

    private static final Logger log = LoggerFactory.getLogger(AgentMemoryServiceImpl.class);

    private final MemoryRepository repository;
    private final MemoryConfig config;

    public AgentMemoryServiceImpl(MemoryRepository repository, MemoryConfig config) {
        this.repository = repository;
        this.config = config;
    }

    // ============================================================
    // WRITE
    // ============================================================

    @Override
    public MemoryEntry observe(UUID userId, MemoryType type, String typeContext,
            String content, double importance, double confidence,
            String source, List<String> tags,
            Map<String, Object> metadata) {
        MemoryEntry entry = MemoryEntry.builder()
                .userId(userId)
                .memoryType(type)
                .typeContext(typeContext)
                .content(content)
                .importance(importance)
                .confidence(confidence)
                .source(source)
                .tags(tags)
                .metadata(metadata)
                .build();
        MemoryEntry saved = repository.save(entry);
        log.debug("Stored memory [{}] for user {}: {}",
                type, userId, truncate(content, 80));
        return saved;
    }

    @Override
    @Transactional
    public void observeBatch(List<MemoryObservation> observations) {
        List<MemoryEntry> entries = observations.stream()
                .map(o -> MemoryEntry.builder()
                        .userId(o.userId())
                        .memoryType(o.type())
                        .typeContext(o.typeContext())
                        .content(o.content())
                        .importance(clamp(o.importance(), 0.0, 1.0))
                        .confidence(clamp(o.confidence(), 0.0, 1.0))
                        .source(o.source())
                        .tags(o.tags())
                        .metadata(o.metadata())
                        .expiresAt(o.expiresAt())
                        .build())
                .collect(java.util.stream.Collectors.toList());
        repository.saveAll(entries);
        log.debug("Stored batch of {} memories", entries.size());
    }

    // ============================================================
    // READ buildContext is the primary API
    // ============================================================

    @Override
    public MemoryContext buildContext(UUID userId, ContextType contextType) {
        Objects.requireNonNull(userId, "userId must not be null");

        MemoryProfile profile = buildProfile(userId);
        List<MemoryEntry> relevant = recallRelevantForContext(userId, contextType);
        List<RiskFlag> risks = extractRisks(relevant);
        List<StrategyInsight> strategies = extractStrategies(relevant);
        List<BehavioralPattern> patterns = extractPatterns(relevant);
        Map<String, String> metrics = extractMetrics(relevant, contextType);

        return MemoryContext.builder()
                .userId(userId)
                .contextType(contextType)
                .profile(profile)
                .relevantMemories(relevant)
                .activeRisks(risks)
                .effectiveStrategies(strategies)
                .patterns(patterns)
                .metrics(metrics)
                .build();
    }

    /**
     * Selects the right slice of memories for each context type.
     *
     * DAILY_REVIEW: profile + 7-day trend + active risks + strategies
     * PLANNING: profile + effective strategies + recent state + risks
     * CHAT: recent episodes + current state + preferences
     * SAFETY_CHECK: risk flags + profile constraints only
     * INSIGHT: all patterns + strategies + long trends
     */
    private List<MemoryEntry> recallRelevantForContext(UUID userId, ContextType contextType) {
        Instant now = Instant.now();

        return switch (contextType) {
            case DAILY_REVIEW -> repository.findRelevant(
                    userId, null,
                    BigDecimal.valueOf(config.dailyReviewMinImportance()),
                    null, config.contextLimit());

            case PLANNING -> {
                // Profile + recent strategies + current state
                List<MemoryEntry> profile = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.PROFILE);
                List<MemoryEntry> strategies = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.STRATEGY_INSIGHT);
                List<MemoryEntry> state = repository
                        .findByUserIdAndMemoryTypeOrderByCreatedAtDesc(userId, MemoryType.CURRENT_STATE);
                List<MemoryEntry> risks = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.RISK_FLAG);
                yield merge(profile, strategies, state, risks, config.contextLimit());
            }

            case CHAT -> {
                // Recent episodes + current state + preferences
                List<MemoryEntry> episodes = repository
                        .findByUserIdAndMemoryTypeOrderByCreatedAtDesc(userId, MemoryType.EPISODE);
                List<MemoryEntry> state = repository
                        .findByUserIdAndMemoryTypeOrderByCreatedAtDesc(userId, MemoryType.CURRENT_STATE);
                List<MemoryEntry> prefs = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.PREFERENCE);
                yield merge(episodes, state, prefs, java.util.Collections.emptyList(), config.contextLimit());
            }

            case SAFETY_CHECK -> {
                // Risks + profile constraints
                List<MemoryEntry> risks = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.RISK_FLAG);
                List<MemoryEntry> profile = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.PROFILE);
                yield merge(risks, profile, java.util.Collections.emptyList(), Collections.emptyList(),
                        config.contextLimit());
            }

            case INSIGHT -> {
                // All patterns + strategies + long trends
                List<MemoryEntry> patterns = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.BEHAVIORAL_PATTERN);
                List<MemoryEntry> strategies = repository
                        .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.STRATEGY_INSIGHT);
                List<MemoryEntry> episodes = repository
                        .findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
                                userId, now.minus(Duration.ofDays(30)), now);
                yield merge(patterns, strategies, episodes, java.util.Collections.emptyList(), config.contextLimit());
            }
        };
    }

    @Override
    public List<MemoryEntry> recall(MemoryQuery query) {
        return repository.findRelevant(
                query.userId(),
                query.memoryType() != null ? query.memoryType().name() : null,
                query.minImportance() != null ? BigDecimal.valueOf(query.minImportance()) : null,
                query.minConfidence() != null ? BigDecimal.valueOf(query.minConfidence()) : null,
                query.limit());
    }

    @Override
    public List<MemoryEntry> recallByType(UUID userId, MemoryType type, int limit) {
        return repository.findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, type)
                .stream()
                .limit(limit)
                .peek(e -> recordAccess(e.getId()))
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Optional<MemoryEntry> findById(UUID memoryId) {
        return repository.findById(memoryId);
    }

    // ============================================================
    // UPDATE / REINFORCE
    // ============================================================

    @Override
    @Transactional
    public void adjustImportance(UUID memoryId, double delta) {
        repository.findById(memoryId).ifPresent(entry -> {
            entry.adjustImportance(delta);
            repository.save(entry);
            log.debug("Adjusted importance of memory {} by {}", memoryId, delta);
        });
    }

    @Override
    @Transactional
    public void recordAccess(UUID memoryId) {
        repository.findById(memoryId).ifPresent(entry -> {
            entry.recordAccess();
            repository.save(entry);
        });
    }

    // ============================================================
    // MAINTENANCE
    // ============================================================

    @Override
    @Transactional
    public int decayAndPrune(UUID userId) {
        List<MemoryEntry> all = repository.findByUserIdOrderByImportanceDesc(userId);
        int pruned = 0;

        for (MemoryEntry entry : all) {
            // Skip high-importance memories (profile, active risks)
            if (entry.importanceDouble() >= config.decayProtectionThreshold()) {
                continue;
            }

            double daysSinceAccess = Duration.between(entry.getLastAccessedAt(), Instant.now())
                    .toHours() / 24.0;
            if (daysSinceAccess < 1)
                continue;

            // Decay: importance drops based on type decay rate and time since last access
            double decayRate = entry.getMemoryType().getDecayRate();
            // High-importance memories resist decay
            double resistanceFactor = 1.0 - (entry.importanceDouble() * 0.5);
            double decayFactor = decayRate * resistanceFactor * daysSinceAccess;

            double newImportance = entry.importanceDouble() * (1.0 - Math.min(decayFactor, 0.5));

            if (newImportance < config.pruneFloor()) {
                repository.delete(entry);
                pruned++;
                log.debug("Pruned memory {} (importance fell to {})", entry.getId(), newImportance);
            } else {
                entry.adjustImportance(newImportance - entry.importanceDouble());
                repository.save(entry);
            }
        }

        if (pruned > 0) {
            log.info("Decay cycle for user {}: pruned {} entries", userId, pruned);
        }
        return pruned;
    }

    @Override
    @Transactional
    public int compress(UUID userId) {
        // Find similar low-importance entries that could be merged into patterns
        List<MemoryEntry> candidates = repository
                .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.EPISODE)
                .stream()
                .filter(e -> e.importanceDouble() < config.compressImportanceThreshold())
                .collect(java.util.stream.Collectors.toList());

        if (candidates.size() < config.compressMinGroupSize())
            return 0;

        // Group by typeContext (e.g. "skipped_workout")
        Map<String, List<MemoryEntry>> grouped = candidates.stream()
                .filter(e -> e.getTypeContext() != null)
                .collect(Collectors.groupingBy(MemoryEntry::getTypeContext));

        int compressed = 0;
        for (Map.Entry<String, List<MemoryEntry>> group : grouped.entrySet()) {
            if (group.getValue().size() < config.compressMinGroupSize())
                continue;

            String context = group.getKey();
            int count = group.getValue().size();
            String summary = String.format(
                    "Over the last period, user showed pattern [%s] %d times. " +
                            "First observed: %s. Most recent: %s.",
                    context, count,
                    group.getValue().get(group.getValue().size() - 1).getCreatedAt(),
                    group.getValue().get(0).getCreatedAt());

            // Create a pattern-level memory
            observe(userId, MemoryType.BEHAVIORAL_PATTERN, context,
                    summary, 0.55, 0.6, "memory_compression",
                    java.util.Arrays.asList("compressed", context),
                    java.util.Collections.singletonMap("merged_count", count));

            // Remove individual low-value entries
            repository.deleteAll(group.getValue());
            compressed += group.getValue().size();
        }

        if (compressed > 0) {
            log.info("Compression cycle for user {}: compressed {} entries into patterns", userId, compressed);
        }
        return compressed;
    }

    @Override
    @Transactional
    public int purgeExpired() {
        int deleted = repository.deleteExpired(Instant.now());
        if (deleted > 0) {
            log.info("Purged {} expired memories", deleted);
        }
        return deleted;
    }

    // ============================================================
    // ADMIN
    // ============================================================

    @Override
    public long countByUser(UUID userId) {
        return repository.countByUserId(userId);
    }

    @Override
    @Transactional
    public void deleteAllForUser(UUID userId) {
        repository.deleteByUserId(userId);
        log.info("Deleted all memories for user {}", userId);
    }

    // ============================================================
    // INTERNAL HELPERS
    // ============================================================

    private MemoryProfile buildProfile(UUID userId) {
        List<MemoryEntry> profileMemories = repository
                .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.PROFILE);
        List<MemoryEntry> stateMemories = repository
                .findByUserIdAndMemoryTypeOrderByCreatedAtDesc(userId, MemoryType.CURRENT_STATE);
        List<MemoryEntry> riskMemories = repository
                .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.RISK_FLAG);
        List<MemoryEntry> prefMemories = repository
                .findByUserIdAndMemoryTypeOrderByImportanceDesc(userId, MemoryType.PREFERENCE);

        // Extract facts from profile memories
        int heightCm = 174; // default
        BigDecimal weightKg = BigDecimal.valueOf(0);
        String occupation = "";
        String goal = "";
        int streakDays = 0;
        List<String> prefs = new ArrayList<>();
        List<String> risks = new ArrayList<>();

        for (MemoryEntry entry : profileMemories) {
            String c = entry.getContent();
            Map<String, Object> meta = entry.getMetadata();
            if (meta.containsKey("heightCm"))
                heightCm = ((Number) meta.get("heightCm")).intValue();
            if (meta.containsKey("weightKg"))
                weightKg = BigDecimal.valueOf(((Number) meta.get("weightKg")).doubleValue());
            if (meta.containsKey("occupation"))
                occupation = (String) meta.get("occupation");
            if (meta.containsKey("goal"))
                goal = (String) meta.get("goal");
            if (meta.containsKey("streakDays"))
                streakDays = ((Number) meta.get("streakDays")).intValue();
        }

        // Use most recent state for current weight
        if (!stateMemories.isEmpty()) {
            MemoryEntry latest = stateMemories.get(0);
            Map<String, Object> meta = latest.getMetadata();
            if (meta.containsKey("weightKg")) {
                weightKg = BigDecimal.valueOf(((Number) meta.get("weightKg")).doubleValue());
            }
        }

        for (MemoryEntry entry : prefMemories) {
            prefs.add(entry.getContent());
        }
        for (MemoryEntry entry : riskMemories) {
            risks.add(entry.getContent());
        }

        return new MemoryProfile(heightCm, weightKg, occupation, goal,
                streakDays, prefs, risks);
    }

    private List<RiskFlag> extractRisks(List<MemoryEntry> entries) {
        return entries.stream()
                .filter(e -> e.getMemoryType() == MemoryType.RISK_FLAG)
                .filter(e -> e.importanceDouble() > config.riskMinImportance())
                .map(e -> new RiskFlag(
                        e.getContent(),
                        e.confidenceDouble(),
                        e.getSource(),
                        e.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());
    }

    private List<StrategyInsight> extractStrategies(List<MemoryEntry> entries) {
        return entries.stream()
                .filter(e -> e.getMemoryType() == MemoryType.STRATEGY_INSIGHT)
                .map(e -> {
                    Map<String, Object> meta = e.getMetadata();
                    boolean effective = meta.containsKey("effective") && (boolean) meta.get("effective");
                    return new StrategyInsight(
                            e.getContent(),
                            effective,
                            e.confidenceDouble(),
                            meta.containsKey("evidence") ? (String) meta.get("evidence") : "",
                            e.getLastAccessedAt());
                })
                .sorted((a, b) -> Boolean.compare(b.effective(), a.effective()))
                .collect(java.util.stream.Collectors.toList());
    }

    private List<BehavioralPattern> extractPatterns(List<MemoryEntry> entries) {
        return entries.stream()
                .filter(e -> e.getMemoryType() == MemoryType.BEHAVIORAL_PATTERN)
                .map(e -> {
                    Map<String, Object> meta = e.getMetadata();
                    String suggestedAction = meta.containsKey("suggestedAction")
                            ? (String) meta.get("suggestedAction")
                            : "monitor";
                    return new BehavioralPattern(
                            e.getContent(),
                            e.confidenceDouble(),
                            e.getSource(),
                            suggestedAction,
                            e.getCreatedAt(),
                            e.getLastAccessedAt());
                })
                .collect(java.util.stream.Collectors.toList());
    }

    private Map<String, String> extractMetrics(List<MemoryEntry> entries, ContextType contextType) {
        Map<String, String> metrics = new LinkedHashMap<>();

        switch (contextType) {
            case DAILY_REVIEW -> {
                long episodeCount = entries.stream()
                        .filter(e -> e.getMemoryType() == MemoryType.EPISODE).count();
                long riskCount = entries.stream()
                        .filter(e -> e.getMemoryType() == MemoryType.RISK_FLAG).count();
                metrics.put("relevant_memories", String.valueOf(entries.size()));
                metrics.put("recent_episodes", String.valueOf(episodeCount));
                metrics.put("active_risks", String.valueOf(riskCount));
            }
            case PLANNING -> {
                long strategyCount = entries.stream()
                        .filter(e -> e.getMemoryType() == MemoryType.STRATEGY_INSIGHT).count();
                metrics.put("available_strategies", String.valueOf(strategyCount));
            }
            default -> metrics.put("relevant_memories", String.valueOf(entries.size()));
        }

        return metrics;
    }

    /**
     * Merge multiple ordered lists, deduplicate by ID, limit total.
     */
    @SafeVarargs
    private List<MemoryEntry> merge(List<MemoryEntry>... lists) {
        Set<UUID> seen = new HashSet<>();
        List<MemoryEntry> result = new ArrayList<>();
        for (List<MemoryEntry> list : lists) {
            for (MemoryEntry entry : list) {
                if (seen.add(entry.getId())) {
                    result.add(entry);
                }
            }
        }
        return result;
    }

    /**
     * Merge with a limit.
     */
    private List<MemoryEntry> merge(List<MemoryEntry> a, List<MemoryEntry> b,
            List<MemoryEntry> c, List<MemoryEntry> d, int limit) {
        return merge(a, b, c, d).stream().limit(limit).collect(java.util.stream.Collectors.toList());
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static String truncate(String s, int maxLen) {
        return s != null && s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }

    @Override
    public MemoryEntry observe(UUID userId, MemoryType type, String content, double importance, double confidence,
            String source) {
        throw new UnsupportedOperationException("Unimplemented method 'observe'");
    }
}
