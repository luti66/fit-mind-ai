package com.fitmind.memory;

/**
 * Types of memories the Agent maintains about a user.
 *
 * Each type has distinct lifecycle characteristics:
 * - PROFILE: Highly stable, near-permanent, very slow decay
 * - BEHAVIORAL_PATTERN: Medium stability, inferred from multiple observations
 * - PREFERENCE: Semi-stable, reinforced by consistent user behavior
 * - EPISODE: Specific events, moderate decay, high contextual retrieval value
 * - STRATEGY_INSIGHT: What worked or didn't, reinforced by outcomes
 * - CURRENT_STATE: Transient snapshots (today's weight, mood), fast decay
 * - RISK_FLAG: Safety-critical, low decay floor (never fully forgotten)
 */
public enum MemoryType {
    PROFILE("profile", "Stable user facts (height, occupation, goal)", 0.90, 0.05),
    BEHAVIORAL_PATTERN("behavioral_pattern", "Recurring patterns inferred from history", 0.60, 0.10),
    PREFERENCE("preference", "User likes, dislikes, and what resonates", 0.70, 0.08),
    EPISODE("episode", "Specific events or interactions", 0.40, 0.15),
    STRATEGY_INSIGHT("strategy_insight", "What strategies proved effective or ineffective", 0.65, 0.10),
    CURRENT_STATE("current_state", "Transient recent state (today's snapshot)", 0.30, 0.30),
    RISK_FLAG("risk_flag", "Safety considerations and contraindications", 0.85, 0.02);

    private final String code;
    private final String description;
    private final double defaultImportance;
    private final double decayRate;

    MemoryType(String code, String description, double defaultImportance, double decayRate) {
        this.code = code;
        this.description = description;
        this.defaultImportance = defaultImportance;
        this.decayRate = decayRate;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }
    public double getDefaultImportance() { return defaultImportance; }
    public double getDecayRate() { return decayRate; }

    public static MemoryType fromCode(String code) {
        for (MemoryType t : values()) {
            if (t.code.equals(code)) return t;
        }
        throw new IllegalArgumentException("Unknown memory type code: " + code);
    }
}
