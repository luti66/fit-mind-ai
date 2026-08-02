package com.fitmind.agent;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Lightweight keyword-based intent classifier.
 * Keep all intent tuning in this class so new categories can be added later.
 */
@Service
public class IntentClassifier {

    private record IntentRule(IntentType type, List<String> keywords) {}

    private static final List<IntentRule> RULES = List.of(
            new IntentRule(IntentType.DATA, List.of(
                    "体重", "bmi", "身高", "完成率", "任务", "数据", "指标", "趋势",
                    "周报", "报告", "我的状态")),
            new IntentRule(IntentType.FOOD, List.of(
                    "吃", "饮食", "食谱", "热量", "蛋白质", "碳水", "脂肪", "火锅",
                    "外卖", "奶茶", "早饭", "午饭", "晚饭", "零食", "营养", "卡路里")),
            new IntentRule(IntentType.TRAINING, List.of(
                    "训练", "运动", "锻炼", "健身", "减脂", "减重", "减肥", "跑步",
                    "力量", "有氧", "无氧", "深蹲", "卧推", "拉伸", "动作", "组数",
                    "次数", "计划")),
            new IntentRule(IntentType.EMOTION, List.of(
                    "不想动", "没动力", "坚持不下去", "放弃", "焦虑", "压力", "太累",
                    "没时间", "情绪", "难过", "懒惰", "拖延", "动力"))
    );

    /**
     * Classify a user message into a single intent.
     * Falls back to GENERAL when no keyword matches.
     */
    public IntentType classify(String message) {
        if (message == null || message.isBlank()) {
            return IntentType.GENERAL;
        }
        String normalized = message.toLowerCase(Locale.ROOT);
        IntentType best = IntentType.GENERAL;
        int bestScore = 0;
        for (IntentRule rule : RULES) {
            int score = 0;
            for (String keyword : rule.keywords()) {
                if (normalized.contains(keyword.toLowerCase(Locale.ROOT))) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = rule.type();
            }
        }
        return best;
    }
}
