package com.fitmind.plan;

import com.fitmind.plan.TaskModels.DailyPlan;
import com.fitmind.plan.TaskModels.DailyTask;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Plan service backed by the daily_tasks table.
 *
 * If no tasks exist for today, seeds the default low-impact plan.
 * Task completion is persisted so the UI keeps state across refreshes.
 */
@Service
public class PlanService {

    private static final String STRATEGY = "低冲击、低压力、保持连续性";

    private final DailyTaskRepository taskRepository;
    private final UUID defaultUserId;

    public PlanService(DailyTaskRepository taskRepository, UUID defaultUserId) {
        this.taskRepository = taskRepository;
        this.defaultUserId = defaultUserId;
    }

    public DailyPlan today() {
        LocalDate today = LocalDate.now();
        List<DailyTaskEntity> entities =
                taskRepository.findByUserIdAndTaskDateOrderBySortOrderAsc(defaultUserId, today);
        if (entities.isEmpty()) {
            entities = seedToday(today);
        }
        List<DailyTask> tasks = entities.stream().map(this::toModel).toList();
        return new DailyPlan(today.toString(), STRATEGY, tasks);
    }

    public DailyTask updateTaskStatus(UUID taskId, boolean completed) {
        DailyTaskEntity entity = taskRepository.findByIdAndUserId(taskId, defaultUserId)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在: " + taskId));
        entity.setStatus(completed ? "done" : "todo");
        taskRepository.save(entity);
        return toModel(entity);
    }

    private List<DailyTaskEntity> seedToday(LocalDate today) {
        List<DailyTaskEntity> seeds = List.of(
                seed(today, "walk-8", "饭后步行 8 分钟", "能说话的速度即可。", "movement", 2, 0),
                seed(today, "meal-log", "记录一餐", "估算也可以，先建立数据连续性。", "food", 1, 1),
                seed(today, "stretch-5", "拉伸 5 分钟", "肩部和臀部优先。", "movement", 1, 2),
                seed(today, "mood-log", "记录情绪", "用于判断明天计划强度。", "mood", 1, 3)
        );
        return taskRepository.saveAll(seeds);
    }

    private DailyTaskEntity seed(LocalDate today, String key, String title, String description,
                                 String type, int difficulty, int sortOrder) {
        UUID id = UUID.nameUUIDFromBytes(("fitmind-task-" + key).getBytes(StandardCharsets.UTF_8));
        return new DailyTaskEntity(id, defaultUserId, today, title, type, difficulty, "todo", description, sortOrder);
    }

    private DailyTask toModel(DailyTaskEntity e) {
        return new DailyTask(e.getId().toString(), e.getTitle(),
                e.getDescription() != null ? e.getDescription() : "",
                e.getTaskType(), e.getDifficulty(), e.getStatus());
    }
}
