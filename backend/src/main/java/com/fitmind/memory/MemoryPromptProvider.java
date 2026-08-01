package com.fitmind.memory;



import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class MemoryPromptProvider {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, MMM d").withLocale(Locale.ENGLISH);
    private static final ZoneId TZ = ZoneId.of("Asia/Shanghai");

    public String buildContextSection(MemoryContext ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("## Memory Context\n\n");
        // We use English prompts since Chinese chars can cause encoding issues
        sb.append("### User Profile (high confidence)\n");
        if (ctx.profile() != null) {
            sb.append("- Height: ").append(ctx.profile().heightCm()).append("cm\n");
            sb.append("- Weight: ").append(ctx.profile().currentWeightKg()).append("kg\n");
        }
        sb.append("\n### Recent Memories\n");
        for (MemoryEntry e : ctx.relevantMemories()) {
            if (e.getContent() != null) {
                sb.append("- [").append(confidenceLabel(e.confidenceDouble())).append("] ")
                  .append(truncate(e.getContent(), 100)).append("\n");
            }
        }
        if (!ctx.activeRisks().isEmpty()) {
            sb.append("\n### Active Risks\n");
            for (RiskFlag r : ctx.activeRisks()) {
                sb.append("- ").append(r.description()).append("\n");
            }
        }
        sb.append("\n### Analysis\nBased on the above, what is your assessment?");
        return sb.toString();
    }

    private static String confidenceLabel(double c) {
        if (c >= 0.8) return "high";
        if (c >= 0.5) return "medium";
        return "low";
    }
    private static String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "..." : s;
    }
}