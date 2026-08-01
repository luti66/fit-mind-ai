package com.fitmind.plan;

import java.util.List;

public final class TaskModels {
    private TaskModels() {}

    public record DailyTask(String id, String title, String description, String type, int difficulty, String status) {}
    public record DailyPlan(String date, String strategy, List<DailyTask> tasks) {}
    public record TaskUpdateRequest(boolean completed) {}
}
