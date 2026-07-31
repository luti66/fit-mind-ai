package com.fitmind.agent;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fitmind.metrics.HealthMetricModels.MetricPoint;
import com.fitmind.plan.TaskModels.DailyTask;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class AgentModels {
    private AgentModels() {}

    public static class AgentAction {
        private final String type;
        private final String title;
        private final String content;
        private final String priority;

        public AgentAction(String type, String title, String content, String priority) {
            this.type = type;
            this.title = title;
            this.content = content;
            this.priority = priority;
        }

        @JsonProperty("type")
        public String type() { return type; }

        @JsonProperty("title")
        public String title() { return title; }

        @JsonProperty("content")
        public String content() { return content; }

        @JsonProperty("priority")
        public String priority() { return priority; }
    }

    public static class AgentReview {
        private final String summary;
        private final String reasoning;
        private final String reflection;
        private final List<AgentAction> actions;

        @JsonCreator
        public AgentReview(@JsonProperty("summary") String summary,
                           @JsonProperty("reasoning") String reasoning,
                           @JsonProperty("reflection") String reflection,
                           @JsonProperty("actions") List<AgentAction> actions) {
            this.summary = summary;
            this.reasoning = reasoning;
            this.reflection = reflection;
            this.actions = actions;
        }

        @JsonProperty("summary")
        public String summary() { return summary; }

        @JsonProperty("reasoning")
        public String reasoning() { return reasoning; }

        @JsonProperty("reflection")
        public String reflection() { return reflection; }

        @JsonProperty("actions")
        public List<AgentAction> actions() { return actions; }
    }

    public static class ChatRequest {
        private final String message;

        @JsonCreator
        public ChatRequest(@JsonProperty("message") String message) {
            this.message = message;
        }

        @JsonProperty("message")
        public String message() { return message; }
    }

    public static class ChatResponse {
        private final String answer;
        private final List<AgentAction> actions;

        @JsonCreator
        public ChatResponse(@JsonProperty("answer") String answer,
                            @JsonProperty("actions") List<AgentAction> actions) {
            this.answer = answer;
            this.actions = actions;
        }

        @JsonProperty("answer")
        public String answer() { return answer; }

        @JsonProperty("actions")
        public List<AgentAction> actions() { return actions; }
    }

    /**
     * A brief, serializable summary of a memory entry.
     */
    public record MemoryBrief(String type, String content, double importance, String createdAt) {}

    /**
     * A brief, serializable summary of a weekly report row.
     */
    public record WeeklyReportSummary(String period, String assessment, String headline, double avgCompletion) {}

    /**
     * Synthesized user context assembled from real database tables.
     */
    public record AgentContext(
            String name,
            int height,
            String occupation,
            String primaryGoal,
            BigDecimal weight,
            BigDecimal bmi,
            List<MetricPoint> trend,
            List<DailyTask> todayTasks,
            int completedTasks,
            int totalTasks,
            int completionRate,
            List<WeeklyReportSummary> weeklyReports,
            List<MemoryBrief> memories
    ) {}
}
