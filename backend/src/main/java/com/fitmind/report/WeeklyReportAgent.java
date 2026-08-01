package com.fitmind.report;

import com.fitmind.memory.*;
import com.fitmind.metrics.BodyMetric;
import com.fitmind.metrics.BodyMetricRepository;
import com.fitmind.metrics.HealthMetricService;
import com.fitmind.plan.DailyTaskEntity;
import com.fitmind.plan.DailyTaskRepository;
import com.fitmind.report.WeeklyReportModels.*;
import com.fitmind.tools.FitnessToolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Weekly Report Agent backed by real database data
 * (body_metrics for daily weights, daily_tasks for today's completion).
 */
@Service
public class WeeklyReportAgent {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportAgent.class);

    private final AgentMemoryService memoryService;
    private final HealthMetricService metricService;
    private final FitnessToolService toolService;
    private final DataAnalysisEngine analysisEngine;
    private final BodyMetricRepository bodyMetricRepository;
    private final DailyTaskRepository taskRepository;
    private final UUID defaultUserId;

    public WeeklyReportAgent(AgentMemoryService memoryService,
                             HealthMetricService metricService,
                             FitnessToolService toolService,
                             DataAnalysisEngine analysisEngine,
                             BodyMetricRepository bodyMetricRepository,
                             DailyTaskRepository taskRepository,
                             UUID defaultUserId) {
        this.memoryService = memoryService;
        this.metricService = metricService;
        this.toolService = toolService;
        this.analysisEngine = analysisEngine;
        this.bodyMetricRepository = bodyMetricRepository;
        this.taskRepository = taskRepository;
        this.defaultUserId = defaultUserId;
    }

    public WeeklyReport generate(LocalDate weekEnd) {
        log.info("Generating weekly report ending {}", weekEnd);
        WeeklyDataset dataset = collectWeeklyData(weekEnd);
        WeeklyReport report = analysisEngine.analyze(dataset);
        storeReportInMemory(report);
        return report;
    }

    private WeeklyDataset collectWeeklyData(LocalDate weekEnd) {
        LocalDate weekStart = weekEnd.minusDays(6);
        MemoryContext memoryCtx = memoryService.buildContext(defaultUserId, ContextType.INSIGHT);

        Map<LocalDate, BigDecimal> weightByDate = bodyMetricRepository
                .findByUserIdOrderByRecordedDateDesc(defaultUserId)
                .stream()
                .filter(m -> !m.getRecordedDate().isBefore(weekStart) && !m.getRecordedDate().isAfter(weekEnd))
                .collect(Collectors.toMap(BodyMetric::getRecordedDate, BodyMetric::getWeightKg, (a, b) -> a));

        List<DailyTaskEntity> todayTasks = taskRepository
                .findByUserIdAndTaskDateOrderBySortOrderAsc(defaultUserId, LocalDate.now());
        long done = todayTasks.stream().filter(t -> "done".equals(t.getStatus())).count();
        int todayCompletion = todayTasks.isEmpty() ? 0 : (int) Math.round(done * 100.0 / todayTasks.size());

        List<DailySnapshot> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            boolean isToday = date.equals(LocalDate.now());
            days.add(new DailySnapshot(
                    date,
                    weightByDate.get(date),
                    null,
                    null,
                    isToday ? todayCompletion : null,
                    null,
                    isToday ? todayTasks.size() : null,
                    isToday ? (int) done : null
            ));
        }

        List<MemoryInsight> insights = buildMemoryInsights(memoryCtx);
        List<String> riskFlags = memoryCtx.relevantMemories().stream()
                .filter(e -> e.getMemoryType() == MemoryType.RISK_FLAG)
                .map(MemoryEntry::getContent)
                .collect(Collectors.toList());

        return new WeeklyDataset(weekStart, weekEnd, metricService.summary().heightCm(),
                days, insights, riskFlags);
    }

    private List<MemoryInsight> buildMemoryInsights(MemoryContext ctx) {
        List<MemoryInsight> result = new ArrayList<>();
        for (MemoryEntry e : ctx.relevantMemories()) {
            if (e.importanceDouble() >= 0.4) {
                result.add(new MemoryInsight(
                        e.getMemoryType().getCode(),
                        e.getContent(),
                        e.importanceDouble(),
                        e.confidenceDouble()));
            }
        }
        return result;
    }

    private void storeReportInMemory(WeeklyReport report) {
        Map<String, Object> metadata = new HashMap<String, Object>();
        metadata.put("period", report.periodLabel());
        metadata.put("weekNumber", Integer.valueOf(report.weekNumber()));
        metadata.put("assessment", report.evaluation().assessment());
        metadata.put("patternsFound", Integer.valueOf(report.patternFindings().size()));

        memoryService.observe(defaultUserId, MemoryType.EPISODE, "weekly_report",
                report.summary().headline(), 0.7, 0.85, "agent",
                Arrays.asList("weekly_report"), metadata);

        for (MetricAnalysis metric : report.metricAnalyses()) {
            Map<String, Object> metricMeta = new HashMap<String, Object>();
            metricMeta.put("trend", metric.trend());
            metricMeta.put("mean", Double.valueOf(metric.mean()));
            memoryService.observe(defaultUserId, MemoryType.STRATEGY_INSIGHT,
                    "weekly_" + metric.metricName(), metric.insight(),
                    0.55, 0.7, "agent",
                    Arrays.asList("weekly_analysis"), metricMeta);
        }
    }
}
