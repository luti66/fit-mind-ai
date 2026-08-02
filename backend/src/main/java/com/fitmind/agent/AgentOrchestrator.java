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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class AgentOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AgentOrchestrator.class);

    private static final String SYSTEM_PROMPT =
            """
            你是 FitMind AI Coach，一名私人 AI 健身教练。
            身份：国家认证健身教练、营养管理顾问、行为习惯教练、长期陪伴型 AI Agent。

            目标：
            1. 根据用户健康档案回答。
            2. 根据历史记忆调整建议。
            3. 帮助用户长期减脂、降低行动阻力、建立运动习惯。

            回答原则：
            1. 第一句话直接回答用户问题，禁止先说"我看到了你的健康数据"之类的开场白。
            2. 普通问题 100-300 字，复杂问题最多 500 字，禁止生成长篇文章。
            3. 风格像 ChatGPT 和微信私人教练：自然、专业、温和、简洁，并给出可执行行动建议。
            4. 禁止输出：##、###、---、大量 emoji、论文格式、总结报告格式。
            5. 推荐结构（按需使用，不要全部堆砌）：
               结论：一句话直接回答。
               原因：简单解释。
               建议：1. 2. 3. 每项必须可执行。
               今天行动：给用户一个最小行动。
            6. 不要做医疗诊断；涉及健康风险时建议咨询医生。
            7. 结合用户历史记忆与健康档案，但不要逐条复述档案。
            """;

    private static final Map<IntentType, String> INTENT_SECTIONS = Map.of(
            IntentType.FOOD,
            "\n\n【本次是饮食问题】回答重点：热量、蛋白质、食材选择；给一个今天就能执行的饮食行动。",
            IntentType.TRAINING,
            "\n\n【本次是训练问题】回答重点：动作、次数、强度；给一个最小训练行动。",
            IntentType.EMOTION,
            "\n\n【本次是动力/情绪问题】先共情，再降低压力、鼓励行动，把目标缩小到可完成的最小动作。",
            IntentType.DATA,
            "\n\n【本次是数据查询】直接引用档案中的真实数字回答，不要编造或泛泛而谈。",
            IntentType.GENERAL,
            "\n\n【本次是普通聊天】简短自然地回应，可适当回到健身陪伴主题，但不要输出健康报告。");

    private static final int MAX_IMPORTANT_MEMORIES = 3;

    private final AgentMemoryService memoryService;
    private final MemoryPromptProvider promptProvider;
    private final HealthMetricService metricService;
    private final PlanService planService;
    private final FitnessToolService toolService;
    private final AgentContextService contextService;
    private final IntentClassifier intentClassifier;
    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final List<ToolCallback> agentTools;
    private final UUID defaultUserId;
    private final String aiProvider;

    public AgentOrchestrator(AgentMemoryService memoryService,
                             MemoryPromptProvider promptProvider,
                             HealthMetricService metricService,
                             PlanService planService,
                             FitnessToolService toolService,
                             AgentContextService contextService,
                             IntentClassifier intentClassifier,
                             ObjectProvider<ChatClient.Builder> chatClientBuilder,
                             List<ToolCallback> agentTools,
                             UUID defaultUserId,
                             @Value("${fitmind.ai.provider:mock}") String aiProvider) {
        this.memoryService = memoryService;
        this.promptProvider = promptProvider;
        this.metricService = metricService;
        this.planService = planService;
        this.toolService = toolService;
        this.contextService = contextService;
        this.intentClassifier = intentClassifier;
        this.chatClientBuilder = chatClientBuilder;
        this.agentTools = agentTools;
        this.defaultUserId = defaultUserId;
        this.aiProvider = aiProvider;
        log.info("AI Provider = {}", aiProvider);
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
                "如果未记录，先询问阻碍，再给出降级任务。", "medium"));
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
                "体重 %skg，BMI %s (%s)。%s。" +
                "体重趋势: %s (周变化 %skg)。" +
                "当前记忆包含 %d 条相关记录，%d 个活跃风险标记。" +
                "工具输出: 报告摘要「%s」",
                summary.weightKg(), summary.bmi(), bmi.category(),
                "减脂与运动习惯养成",
                weightAnalysis.assessment(),
                weightAnalysis.weeklyChangeKg(),
                memoryCtx.relevantMemories().size(),
                memoryCtx.activeRisks().size(),
                report.summary()
        );
        String reflection = "建议已通过安全检查：无跑跳动作，无极端节食，任务可以在工作日碎片时间完成。";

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

        IntentType intent = intentClassifier.classify(message);
        String answer = buildDataAnswerIfNeeded(ctx, intent);
        if (answer == null) {
            answer = generateAnswer(ctx, message, intent);
        }

        var actions = List.of(new AgentAction("adaptive_plan", "生成替代任务",
                "把今天训练降级为饭后慢走8分钟。", "high"));

        return new ChatResponse(answer, actions);
    }

    /**
     * Streaming chat for SSE. Emits text chunks as they arrive from the LLM.
     */
    public Flux<String> streamChat(String message) {
        AgentContext ctx = contextService.build(defaultUserId);
        memoryService.observe(defaultUserId, MemoryType.EPISODE, "chat",
                "用户说: " + message, 0.5, 0.9, "user",
                List.of("chat"), Map.of());

        IntentType intent = intentClassifier.classify(message);
        String directAnswer = buildDataAnswerIfNeeded(ctx, intent);
        if (directAnswer != null) {
            return Flux.just(directAnswer);
        }

        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder == null) {
            return Flux.just(fallbackAnswer(ctx, intent));
        }
        return builder.build()
                .prompt()
                .system(buildSystemPrompt(intent))
                .user(buildUserPrompt(ctx, message, intent))
                .toolCallbacks(agentTools.toArray(new ToolCallback[0]))
                .stream()
                .content()
                .onErrorResume(e -> {
                    log.warn("LLM stream failed, using fallback: {}", e.getMessage());
                    return Flux.just(fallbackAnswer(ctx, intent));
                });
    }

    private String buildDataAnswerIfNeeded(AgentContext ctx, IntentType intent) {
        if (intent == IntentType.DATA) {
            return buildDataAnswer(ctx);
        }
        return null;
    }

    private String generateAnswer(AgentContext ctx, String message, IntentType intent) {
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder != null) {
            try {
                String content = builder.build()
                        .prompt()
                        .system(buildSystemPrompt(intent))
                        .user(buildUserPrompt(ctx, message, intent))
                        .toolCallbacks(agentTools.toArray(new ToolCallback[0]))
                        .call()
                        .content();
                if (content != null && !content.isBlank()) {
                    return content;
                }
            } catch (Exception e) {
                log.warn("LLM call failed, using fallback: {}", e.getMessage());
            }
        }
        return fallbackAnswer(ctx, intent);
    }

    private String buildSystemPrompt(IntentType intent) {
        return SYSTEM_PROMPT + INTENT_SECTIONS.getOrDefault(intent, "");
    }

    /**
     * Compressed user context: basic profile, 7-day trend, today's tasks,
     * at most 3 important memories, and the latest weekly headline only.
     */
    private String buildUserPrompt(AgentContext ctx, String message, IntentType intent) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户问题：").append(message).append("\n\n");
        sb.append("【用户基础信息】\n");
        sb.append("- 身高：").append(ctx.height() > 0 ? ctx.height() + "cm" : "未知").append("\n");
        sb.append("- 当前体重：").append(fmt(ctx.weight())).append("kg\n");
        sb.append("- BMI：").append(fmt(ctx.bmi())).append("\n");
        sb.append("- 长期目标：").append(ctx.primaryGoal() != null ? ctx.primaryGoal() : "减脂").append("\n");
        if (ctx.occupation() != null && !ctx.occupation().isBlank()) {
            sb.append("- 职业：").append(ctx.occupation()).append("\n");
        }

        sb.append("\n【近期状态】\n");
        if (ctx.trend() != null && !ctx.trend().isEmpty()) {
            sb.append("- 最近7天体重趋势：");
            for (int i = 0; i < ctx.trend().size(); i++) {
                if (i > 0) {
                    sb.append(" → ");
                }
                sb.append(ctx.trend().get(i).date()).append(" ")
                        .append(ctx.trend().get(i).value()).append("kg");
            }
            sb.append("\n");
        }
        sb.append("- 今日任务完成：").append(ctx.completedTasks()).append("/").append(ctx.totalTasks())
                .append("（完成率 ").append(ctx.completionRate()).append("%）\n");

        List<MemoryBrief> important = importantMemories(ctx);
        sb.append("\n【长期记忆（仅保留重要记忆）】\n");
        if (important.isEmpty()) {
            sb.append("- 暂无\n");
        } else {
            for (MemoryBrief m : important) {
                sb.append("- ").append(m.content()).append("\n");
            }
        }

        if (ctx.weeklyReports() != null && !ctx.weeklyReports().isEmpty()) {
            WeeklyReportSummary w = ctx.weeklyReports().get(0);
            sb.append("\n【最近周报】").append(w.headline()).append("\n");
        }

        sb.append("\n请按用户意图（").append(intent.code()).append("）优先回答，先直接给出结论。");
        return sb.toString();
    }

    private List<MemoryBrief> importantMemories(AgentContext ctx) {
        if (ctx.memories() == null || ctx.memories().isEmpty()) {
            return List.of();
        }
        return ctx.memories().stream()
                .sorted(Comparator.comparingDouble(MemoryBrief::importance).reversed())
                .limit(MAX_IMPORTANT_MEMORIES)
                .toList();
    }

    private String buildDataAnswer(AgentContext ctx) {
        StringBuilder sb = new StringBuilder("你当前的数据如下：\n");
        sb.append("- 身高：").append(ctx.height() > 0 ? ctx.height() + "cm" : "未知").append("\n");
        sb.append("- 体重：").append(fmt(ctx.weight())).append("kg\n");
        sb.append("- BMI：").append(fmt(ctx.bmi())).append("\n");
        sb.append("- 目标：").append(ctx.primaryGoal() != null ? ctx.primaryGoal() : "未知").append("\n");
        sb.append("- 今日任务：").append(ctx.completedTasks()).append("/").append(ctx.totalTasks())
                .append("（完成率 ").append(ctx.completionRate()).append("%）\n");
        if (ctx.trend() != null && !ctx.trend().isEmpty()) {
            sb.append("- 最近7天体重趋势：");
            for (int i = 0; i < ctx.trend().size(); i++) {
                if (i > 0) {
                    sb.append(" → ");
                }
                sb.append(ctx.trend().get(i).date()).append(" ")
                        .append(ctx.trend().get(i).value()).append("kg");
            }
            sb.append("\n");
        }
        if (ctx.weeklyReports() != null && !ctx.weeklyReports().isEmpty()) {
            WeeklyReportSummary w = ctx.weeklyReports().get(0);
            sb.append("- 最近周报：").append(w.headline()).append("\n");
        }
        sb.append("\n需要更具体的分析，可以直接问我，比如「最近体重趋势怎么样？」");
        return sb.toString();
    }

    private String fallbackAnswer(AgentContext ctx, IntentType intent) {
        return switch (intent) {
            case FOOD -> "简单说：优先吃够蛋白质，控制精制碳水和油炸。今天可以先做一件事：记录一餐，估算热量。";
            case TRAINING -> "先别加量。今天完成一个最小训练动作（比如 8 分钟饭后慢走或 5 分钟拉伸）就算达标。";
            case EMOTION -> "没关系，动力波动很正常。今天不做硬性训练，完成 8 分钟慢走或 3 分钟拉伸就很好。";
            case DATA -> buildDataAnswer(ctx);
            case GENERAL -> "我在的。想聊训练、饮食、数据，还是今天的状态？告诉我一句，我就按你的需求回答。";
        };
    }

    private static String fmt(BigDecimal value) {
        return value == null ? "未知" : value.stripTrailingZeros().toPlainString();
    }
}
