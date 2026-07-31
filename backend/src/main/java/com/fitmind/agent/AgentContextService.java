package com.fitmind.agent;

import com.fitmind.agent.AgentModels.AgentContext;
import com.fitmind.agent.AgentModels.MemoryBrief;
import com.fitmind.agent.AgentModels.WeeklyReportSummary;
import com.fitmind.memory.AgentMemoryService;
import com.fitmind.memory.MemoryEntry;
import com.fitmind.memory.MemoryType;
import com.fitmind.metrics.BodyMetric;
import com.fitmind.metrics.BodyMetricRepository;
import com.fitmind.metrics.HealthMetricModels.MetricPoint;
import com.fitmind.metrics.UserProfile;
import com.fitmind.metrics.UserProfileRepository;
import com.fitmind.plan.DailyTaskEntity;
import com.fitmind.plan.DailyTaskRepository;
import com.fitmind.plan.TaskModels.DailyTask;
import com.fitmind.report.WeeklyReportEntity;
import com.fitmind.report.WeeklyReportRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Builds the full AgentContext from real database tables:
 * user_profiles, body_metrics, daily_tasks, weekly_reports, agent_memories.
 */
@Service
public class AgentContextService {

    private final UserProfileRepository profileRepository;
    private final BodyMetricRepository bodyMetricRepository;
    private final WeeklyReportRepository weeklyReportRepository;
    private final DailyTaskRepository taskRepository;
    private final AgentMemoryService memoryService;

    public AgentContextService(UserProfileRepository profileRepository,
                               BodyMetricRepository bodyMetricRepository,
                               WeeklyReportRepository weeklyReportRepository,
                               DailyTaskRepository taskRepository,
                               AgentMemoryService memoryService) {
        this.profileRepository = profileRepository;
        this.bodyMetricRepository = bodyMetricRepository;
        this.weeklyReportRepository = weeklyReportRepository;
        this.taskRepository = taskRepository;
        this.memoryService = memoryService;
    }

    public AgentContext build(UUID userId) {
        UserProfile profile = profileRepository.findByUserId(userId).orElse(null);
        List<BodyMetric> body = bodyMetricRepository.findByUserIdOrderByRecordedDateDesc(userId);
        List<WeeklyReportEntity> reports = weeklyReportRepository.findByUserIdOrderByPeriodEndDesc(userId);
        List<DailyTaskEntity> tasks = taskRepository
                .findByUserIdAndTaskDateOrderBySortOrderAsc(userId, LocalDate.now());

        int height = profile != null ? profile.getHeightCm() : 0;
        BigDecimal weight = body.isEmpty()
                ? (profile != null ? profile.getInitialWeightKg() : null)
                : body.get(0).getWeightKg();
        BigDecimal bmi = (!body.isEmpty() && body.get(0).getBmi() != null)
                ? body.get(0).getBmi()
                : null;

        List<MetricPoint> trend = new ArrayList<>();
        List<BodyMetric> window = body.size() > 7 ? body.subList(0, 7) : body;
        for (int i = window.size() - 1; i >= 0; i--) {
            BodyMetric m = window.get(i);
            trend.add(new MetricPoint(m.getRecordedDate(), m.getWeightKg()));
        }

        long done = tasks.stream().filter(t -> "done".equals(t.getStatus())).count();
        int completionRate = tasks.isEmpty() ? 0 : (int) Math.round(done * 100.0 / tasks.size());
        List<DailyTask> todayTasks = tasks.stream()
                .map(e -> new DailyTask(e.getId().toString(), e.getTitle(),
                        e.getDescription() != null ? e.getDescription() : "",
                        e.getTaskType(), e.getDifficulty(), e.getStatus()))
                .toList();

        List<WeeklyReportSummary> weekly = reports.stream().limit(3)
                .map(r -> new WeeklyReportSummary(
                        r.getPeriodStart() + " ~ " + r.getPeriodEnd(),
                        r.getAssessment(),
                        r.getHeadline() != null ? r.getHeadline() : "",
                        r.getAvgCompletion() != null ? r.getAvgCompletion().doubleValue() : 0))
                .toList();

        List<MemoryBrief> memories = memoryService.recallByType(userId, MemoryType.EPISODE, 5)
                .stream()
                .map(e -> new MemoryBrief(
                        e.getMemoryType().getCode(),
                        truncate(e.getContent(), 120),
                        e.importanceDouble(),
                        e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""))
                .toList();

        return new AgentContext(
                "用户",
                height,
                profile != null ? profile.getOccupation() : null,
                profile != null ? profile.getPrimaryGoal() : null,
                weight,
                bmi,
                trend,
                todayTasks,
                (int) done,
                tasks.size(),
                completionRate,
                weekly,
                memories
        );
    }

    private static String truncate(String s, int maxLen) {
        return s != null && s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
