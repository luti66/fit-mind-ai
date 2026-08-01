package com.fitmind.memory;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for the memory system.
 *
 * All values have sensible defaults tuned for a fitness coaching Agent
 * with daily interactions. Adjust for different domains or frequencies.
 */
@Component
@ConfigurationProperties(prefix = "fitmind.memory")
public class MemoryConfig {

    /** How many memories to include in a context window */
    private int contextLimit = 50;

    /** Minimum importance for DAILY_REVIEW context retrieval */
    private double dailyReviewMinImportance = 0.3;

    /** Memories above this importance are protected from decay */
    private double decayProtectionThreshold = 0.8;

    /** Importance below this value triggers pruning */
    private double pruneFloor = 0.05;

    /** Only compress episode groups of at least this size */
    private int compressMinGroupSize = 3;

    /** Only compress episodes below this importance threshold */
    private double compressImportanceThreshold = 0.35;

    /** Minimum importance for a risk flag to be surfaced */
    private double riskMinImportance = 0.4;

    /** Maintenance schedule: decay interval in hours */
    private int decayIntervalHours = 6;

    /** Maintenance schedule: compression interval in hours */
    private int compressionIntervalHours = 24;

    /** Maintenance schedule: purge interval in hours */
    private int purgeIntervalHours = 12;

    // --- Getters ---

    public int contextLimit() { return contextLimit; }
    public double dailyReviewMinImportance() { return dailyReviewMinImportance; }
    public double decayProtectionThreshold() { return decayProtectionThreshold; }
    public double pruneFloor() { return pruneFloor; }
    public int compressMinGroupSize() { return compressMinGroupSize; }
    public double compressImportanceThreshold() { return compressImportanceThreshold; }
    public double riskMinImportance() { return riskMinImportance; }
    public int decayIntervalHours() { return decayIntervalHours; }
    public int compressionIntervalHours() { return compressionIntervalHours; }
    public int purgeIntervalHours() { return purgeIntervalHours; }

    // --- Setters (for Spring Boot binding) ---

    public void setContextLimit(int contextLimit) { this.contextLimit = contextLimit; }
    public void setDailyReviewMinImportance(double dailyReviewMinImportance) { this.dailyReviewMinImportance = dailyReviewMinImportance; }
    public void setDecayProtectionThreshold(double decayProtectionThreshold) { this.decayProtectionThreshold = decayProtectionThreshold; }
    public void setPruneFloor(double pruneFloor) { this.pruneFloor = pruneFloor; }
    public void setCompressMinGroupSize(int compressMinGroupSize) { this.compressMinGroupSize = compressMinGroupSize; }
    public void setCompressImportanceThreshold(double compressImportanceThreshold) { this.compressImportanceThreshold = compressImportanceThreshold; }
    public void setRiskMinImportance(double riskMinImportance) { this.riskMinImportance = riskMinImportance; }
    public void setDecayIntervalHours(int decayIntervalHours) { this.decayIntervalHours = decayIntervalHours; }
    public void setCompressionIntervalHours(int compressionIntervalHours) { this.compressionIntervalHours = compressionIntervalHours; }
    public void setPurgeIntervalHours(int purgeIntervalHours) { this.purgeIntervalHours = purgeIntervalHours; }
}
