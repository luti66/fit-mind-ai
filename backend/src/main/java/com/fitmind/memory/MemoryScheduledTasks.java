package com.fitmind.memory;

import com.fitmind.agent.AgentOrchestrator;
import com.fitmind.agent.AgentModels.AgentReview;
import com.fitmind.report.WeeklyReportAgent;
import com.fitmind.report.WeeklyReportModels.WeeklyReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Scheduled maintenance for the memory system and daily/weekly agent tasks.
 *
 * Runs three types of cleanup at configurable intervals:
 * - Decay: reduce importance of old/unused memories
 * - Compress: merge similar low-value memories into patterns
 * - Purge: remove expired memories
 *
 * Also triggers:
 * - Agent daily review at 22:00 (invokes BMI, weight analysis, daily report tools)
 * - Agent weekly report at 22:30 on Sunday (invokes analysis engine + optional LLM)
 *
 * The default-user-id is used since this is a single-user demo.
 * In production, iterate over all active user IDs.
 */
@Component
public class MemoryScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(MemoryScheduledTasks.class);

    private final AgentMemoryService memoryService;
    private final MemoryConfig config;
    private final AgentOrchestrator orchestrator;
    private final WeeklyReportAgent weeklyReportAgent;
    private final UUID defaultUserId;

    public MemoryScheduledTasks(AgentMemoryService memoryService,
                                MemoryConfig config,
                                AgentOrchestrator orchestrator,
                                WeeklyReportAgent weeklyReportAgent,
                                java.util.UUID defaultUserId) {
        this.memoryService = memoryService;
        this.config = config;
        this.orchestrator = orchestrator;
        this.weeklyReportAgent = weeklyReportAgent;
        this.defaultUserId = defaultUserId;
    }

    /**
     * Daily review at 22:00. Invokes AgentOrchestrator which
     * calls BMI, weight analysis, and daily report tools.
     */
    @Scheduled(cron = "0 0 22 * * *")
    public void runDailyReview() {
        log.info("Starting scheduled daily review for user {}", defaultUserId);
        try {
            AgentReview review = orchestrator.dailyReview();
            log.info("Daily review complete: summary='{}', reasoning='{}', reflection='{}', {} actions",
                    truncate(review.summary(), 60),
                    truncate(review.reasoning(), 80),
                    truncate(review.reflection(), 80),
                    review.actions().size());
        } catch (Exception e) {
            log.error("Scheduled daily review failed for user {}", defaultUserId, e);
        }
    }

    /**
     * Weekly report at 22:30 on Sunday.
     * Generates a fully analyzed weekly report using the analysis engine.
     */
    @Scheduled(cron = "0 30 22 * * SUN")
    public void runWeeklyReport() {
        log.info("Starting scheduled weekly report generation for user {}", defaultUserId);
        try {
            WeeklyReport report = weeklyReportAgent.generate(LocalDate.now());
            log.info("Weekly report generated: period={}, assessment={}, " +
                            "consistency={}, patterns={}, metrics={}",
                    report.periodLabel(),
                    report.evaluation().assessment(),
                    String.format("%.2f", report.summary().consistencyScore()),
                    report.patternFindings().size(),
                    report.metricAnalyses().size());
        } catch (Exception e) {
            log.error("Scheduled weekly report generation failed for user {}", defaultUserId, e);
        }
    }

    /**
     * Decay: every 6 hours.
     */
    @Scheduled(fixedRateString = "#{@memoryConfig.decayIntervalHours() * 60 * 60 * 1000}")
    public void runDecay() {
        log.debug("Running memory decay cycle");
        try {
            int pruned = memoryService.decayAndPrune(defaultUserId);
            if (pruned > 0) {
                log.info("Memory decay: pruned {} entries for user {}", pruned, defaultUserId);
            }
        } catch (Exception e) {
            log.error("Memory decay cycle failed", e);
        }
    }

    /**
     * Compression: every 24 hours.
     */
    @Scheduled(fixedRateString = "#{@memoryConfig.compressionIntervalHours() * 60 * 60 * 1000}")
    public void runCompression() {
        log.debug("Running memory compression cycle");
        try {
            int compressed = memoryService.compress(defaultUserId);
            if (compressed > 0) {
                log.info("Memory compression: merged {} entries into patterns for user {}",
                        compressed, defaultUserId);
            }
        } catch (Exception e) {
            log.error("Memory compression cycle failed", e);
        }
    }

    /**
     * Purge expired memories: every 12 hours.
     */
    @Scheduled(fixedRateString = "#{@memoryConfig.purgeIntervalHours() * 60 * 60 * 1000}")
    public void runPurge() {
        log.debug("Running memory purge cycle");
        try {
            int purged = memoryService.purgeExpired();
            if (purged > 0) {
                log.info("Memory purge: removed {} expired entries", purged);
            }
        } catch (Exception e) {
            log.error("Memory purge cycle failed", e);
        }
    }

    /**
     * Initial maintenance at startup (2-minute delay).
     */
    @Scheduled(initialDelay = 120_000, fixedRate = Long.MAX_VALUE)
    public void runStartupMaintenance() {
        log.info("Running startup memory maintenance");
        try {
            memoryService.purgeExpired();
            memoryService.decayAndPrune(defaultUserId);
            log.info("Startup memory maintenance complete");
        } catch (Exception e) {
            log.error("Startup memory maintenance failed", e);
        }
    }

    private static String truncate(String s, int maxLen) {
        return s != null && s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
