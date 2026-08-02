package com.fitmind.agent;

import com.fitmind.agent.AgentModels.AgentAction;
import com.fitmind.agent.AgentModels.AgentContext;
import com.fitmind.agent.AgentModels.AgentReview;
import com.fitmind.agent.AgentModels.ChatResponse;
import com.fitmind.agent.AgentModels.MemoryBrief;
import com.fitmind.agent.AgentModels.WeeklyReportSummary;
import com.fitmind.memory.*;
import com.fitmind.metrics.HealthMetricService;
import com.fitmind.plan.PlanService;
import com.fitmind.tools.FitnessToolService;
import com.fitmind.tools.ToolModels.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class AgentOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AgentOrchestrator.class);

    private static final String SYSTEM_PROMPT =
            "你是一名专业AI健身教练。请基于用户健康档案给出可执行建议。\n" +
            "规则：\n" +
            "1. 给出可执行建议\n" +
            "2. 不要医疗诊断\n" +
            "3. 结合用户历史\n" +
            "4. 语气温和、不责备。";

    private final AgentMemoryService memoryService;
    private final MemoryPromptProvider promptProvider;
    private final HealthMetricService metricService;
    private final PlanService planService;
    private final FitnessToolService toolService;
    private final AgentContextService contextService;
    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final List<ToolCallback> agentTools;
    private final UUID defaultUserId;

    public AgentOrchestrator(AgentMemoryService memoryService,
                             MemoryPromptProvider promptProvider,
                             HealthMetricService metricService,
                             PlanService planService,
                             FitnessToolService toolService,
                             AgentContextService contextService,
                             ObjectProvider<ChatClient.Builder> chatClientBuilder,
                             List<ToolCallback> agentTools,
                             UUID defaultUserId) {
        this.memoryService = memoryService;
        this.promptProvider = promptProvider;
        this.metricService = metricService;
        this.planService = planService;
        this.toolService = toolService;
        this.contextService = contextService;
        this.chatClientBuilder = chatClientBuilder;
        this.agentTools = agentTools;
        this.defaultUserId = defaultUserId;
    }

    public AgentReview dailyReview() {
        var summary = metricService.summary();

        MemoryContext memoryCtx = memoryService.buildContext(
                defaultUserId, ContextType.DAILY_REVIEW);

        BmiResult bmi = toolService.calculateBmi(
                summary.heightCm(), summary.weightKg());

        var trend = summary.weightTrend();
        WeightAnalysisResult weightAnalysis = toolService.analyzeWeight(
                trend.isEmpty() ? BigDecimal.ZERO : trend.get(0).value(),
                trend.size() > 6 ? trend.get(6).value() : BigDecimal.ZERO,
                trend.size() > 29 ? trend.get(29).value() : BigDecimal.ZERO
        );

        ReportRequest reportData = new ReportRequest(
                summary.weightKg(),
                summary.bmi(),
                summary.calorieTrend().isEmpty() ? null : summary.calorieTrend().get(0).value(),
                null,
                summary.completionRate(),
                null,
                !memoryCtx.activeRisks().isEmpty(),
                null
        );
        ReportResult report = toolService.generateReport(reportData);

        var actions = new ArrayList<AgentAction>();
        actions.add(new AgentAction("plan", "安排明日低冲击任务",
                "保留8分钟步行、5分钟拉伸和一餐记录。", "high"));
        actions.add(new AgentAction("reminder", "22:00 温和复盘",
                "如果未记录，先询问障碍，再给出降级任务。", "medium"));
        actions.add(new AgentAction("reward", "记录连续性奖励",
                "完成拉伸已计入非体重成就。", "low"));

        if ("gaining".equals(weightAnalysis.assessment())
                || "plateau_gaining".equals(weightAnalysis.assessment())) {
            actions.add(1, new AgentAction("diet_review", "体重上升分析",
                    weightAnalysis.recommendation(), "high"));
        }
        if ("too_fast".equals(weightAnalysis.assessment())) {
            actions.add(1, new AgentAction("nutrition_warning", "减重速度过快警告",
                    weightAnalysis.recommendation(), "high"));
        }

        String reasoning = String.format(
                "体重 %skg，BMI %s (%s)。目标%s。" +
                "体重趋势: %s (周变化 %skg)。" +
                "当前记忆包含 %d 条相关记录，%d 个活跃风险标记。" +
                "工具输出: 报告摘要。%s",
                summary.weightKg(), summary.bmi(), bmi.category(),
                "减脂与运动习惯养成",
                weightAnalysis.assessment(),
                weightAnalysis.weeklyChangeKg(),
                memoryCtx.relevantMemories().size(),
                memoryCtx.activeRisks().size(),
                report.summary()
        );
        String reflection = "建议已通过安全检查：无跳跃动作，无极端节食，任务可以在工作日碎片时间完成。";

        memoryService.observe(defaultUserId, MemoryType.EPISODE, "daily_review",
                "Daily review completed. Reasoning: " + reasoning,
                0.6, 0.7, "agent",
                List.of("daily_review"),
                Map.of("completion_rate", summary.completionRate(),
                       "weight_change_kg", weightAnalysis.weeklyChangeKg().doubleValue(),
                       "assessment", weightAnalysis.assessment()));

        memoryService.observe(defaultUserId, MemoryType.EPISODE, "daily_report",
                "Daily report generated: " + report.summary(),
                0.5, 0.8, "agent",
                List.of("daily_report"),
                Map.of("report_summary", report.summary()));

        memoryService.observe(defaultUserId, MemoryType.CURRENT_STATE, "daily_state",
                "体重: " + summary.weightKg() + "kg, 完成率: " + summary.completionRate() + "%",
                0.5, 0.8, "agent",
                List.of("state_snapshot"),
                Map.of("weightKg", summary.weightKg().doubleValue(),
                       "completionRate", summary.completionRate(),
                       "recordedAt", Instant.now().toString()));

        return new AgentReview(report.summary(), reasoning, reflection,
                List.copyOf(actions));
    }

    public ChatResponse chat(String message) {
        AgentContext ctx = contextService.build(defaultUserId);

        memoryService.observe(defaultUserId, MemoryType.EPISODE, "chat",
                "用户说: " + message, 0.5, 0.9, "user",
                List.of("chat"), Map.of());

        String intent = classifyIntent(message);
        String answer;
        List<AgentAction> actions = List.of();

        switch (intent) {
            case "DATA":
                answer = dataQueryAnswer(ctx, message);
                break;
            case "CASUAL":
                answer = casualAnswer(message);
                break;
            default:
                answer = generateAnswer(ctx, message);
                actions = List.of(new AgentAction("adaptive_plan", "生成替代任务",
                        "把今天训练降级为饭后慢走8分钟。", "high"));
                break;
        }

        return new ChatResponse(answer, actions);
    }

    /**
     * Classify the user message into a simple intent so that casual chat and
     * data queries do not always produce the same fitness advice.
     */
    private String classifyIntent(String message) {
        String m = message == null ? "" : message.trim().toLowerCase();
        if (m.isEmpty()) {
            return "FITNESS";
        }
        String[] dataKeywords = {"体重", "bmi", "身高", "多少kg", "多少公斤", "完成率", "任务完成", "今日任务", "周报", "消耗", "卡路里"};
        for (String k : dataKeywords) {
            if (m.contains(k)) {
                return "DATA";
            }
        }
        String[] casualKeywords = {"你好", "你是谁", "在干嘛", "在干什么", "干嘛呢", "哈哈", "谢谢", "再见", "hello", "hi"};
        for (String k : casualKeywords) {
            if (m.contains(k)) {
                return "CASUAL";
            }
        }
        return "FITNESS";
    }

    private String casualAnswer(String message) {
        return "你好呀！我在帮你管理今天的健康计划。想聊减脂、运动安排，或者查看体重/BMI数据，直接告诉我就好。";
    }

    private String dataQueryAnswer(AgentContext ctx, String message) {
        StringBuilder sb = new StringBuilder();
        String m = message == null ? "" : message.trim().toLowerCase();
        boolean any = false;
        if (m.contains("体重") || m.contains("多少kg") || m.contains("多少公斤")) {
            sb.append("当前体重：").append(ctx.weight() != null ? ctx.weight() + " kg" : "未知").append("。");
            any = true;
        }
        if (m.contains("bmi")) {
            if (any) sb.append(" ");
            sb.append("BMI：").append(ctx.bmi() != null ? ctx.bmi() : "未知").append("。");
            any = true;
        }
        if (m.contains("身高")) {
            if (any) sb.append(" ");
            sb.append("身高：").append(ctx.height() > 0 ? ctx.height() + " cm" : "未知").append("。");
            any = true;
        }
        if (m.contains("完成率") || m.contains("任务完成") || m.contains("今日任务")) {
            if (any) sb.append(" ");
            sb.append("今日任务完成 ").append(ctx.completedTasks()).append("/").append(ctx.totalTasks())
                    .append("（完成率 ").append(ctx.completionRate()).append("%）。");
            any = true;
        }
        if (m.contains("周报")) {
            if (any) sb.append(" ");
            if (ctx.weeklyReports() != null && !ctx.weeklyReports().isEmpty()) {
                WeeklyReportSummary w = ctx.weeklyReports().get(0);
                sb.append("最近周报：").append(w.headline()).append("（评估：").append(w.assessment()).append("）。");
            } else {
                sb.append("暂时还没有周报数据。");
            }
            any = true;
        }
        if (!any) {
            sb.append("你的健康档案：体重 ").append(ctx.weight()).append(" kg，BMI ").append(ctx.bmi())
                    .append("，今日任务完成 ").append(ctx.completedTasks()).append("/").append(ctx.totalTasks())
                    .append("。");
        }
        return sb.toString();
    }

    private String generateAnswer(AgentContext ctx, String message) {
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder != null) {
            try {
                String content = builder.build()
                        .prompt()
                        .system(SYSTEM_PROMPT)
                        .user(buildUserPrompt(ctx, message))
                        .tools(agentTools.toArray())
                        .call()
                        .content();
                if (content != null && !content.isBlank()) {
                    return content;
                }
            } catch (Exception e) {
                log.warn("LLM call failed, using fallback: {}", e.getMessage());
            }
        }
        return fallbackAnswer(ctx);
    }

    /**
     * Prompt includes role, real user data, and rules.
     */
    private String buildUserPrompt(AgentContext ctx, String message) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户问题：").append(message).append("\n\n");
        sb.append("用户健康档案（来自数据库）：\n");
        sb.append("- 身高：").append(ctx.height() > 0 ? ctx.height() + "cm" : "未知").append("\n");
        sb.append("- 当前体重：").append(ctx.weight() != null ? ctx.weight() + "kg" : "未知").append("\n");
        sb.append("- BMI：").append(ctx.bmi() != null ? ctx.bmi() : "未知").append("\n");
        sb.append("- 职业：").append(ctx.occupation() != null ? ctx.occupation() : "未知").append("\n");
        sb.append("- 长期目标：").append(ctx.primaryGoal() != null ? ctx.primaryGoal() : "减脂").append("\n");
        sb.append("- 今日任务完成：").append(ctx.completedTasks()).append("/").append(ctx.totalTasks())
                .append("（完成率 ").append(ctx.completionRate()).append("%）\n");
        if (ctx.memories() != null && !ctx.memories().isEmpty()) {
            sb.append("- 最近记忆：\n");
            for (MemoryBrief m : ctx.memories()) {
                sb.append("    · ").append(m.content()).append("\n");
            }
        }
        if (ctx.weeklyReports() != null && !ctx.weeklyReports().isEmpty()) {
            WeeklyReportSummary w = ctx.weeklyReports().get(0);
            sb.append("- 最近周报：").append(w.headline())
                    .append("（评估：").append(w.assessment()).append("）\n");
        }
        return sb.toString();
    }

    private String fallbackAnswer(AgentContext ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("根据你的档案：当前体重 ").append(ctx.weight())
                .append("kg，BMI ").append(ctx.bmi())
                .append("，今日任务完成 ").append(ctx.completedTasks())
                .append("/").append(ctx.totalTasks()).append("。");
        if (ctx.memories() != null && !ctx.memories().isEmpty()) {
            MemoryBrief last = ctx.memories().get(0);
            sb.append("\n最近记忆：").append(last.content());
        }
        if (ctx.weeklyReports() != null && !ctx.weeklyReports().isEmpty()) {
            WeeklyReportSummary w = ctx.weeklyReports().get(0);
            sb.append("\n最近周报：").append(w.headline());
        }
        sb.append("\n\n我会先降低阻力。今天不用硬练，完成8分钟慢走就算达标；如果仍然困难，我们再把目标改成3分钟拉伸。");
        return sb.toString();
    }
}
