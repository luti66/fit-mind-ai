package com.fitmind.report;

import com.fitmind.report.WeeklyReportModels.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class DataAnalysisEngine {

    public static final String TREND_IMP = "improving";
    public static final String TREND_DEC = "declining";
    public static final String TREND_STB = "stable";
    public static final String TREND_VOL = "volatile";
    public static final String TREND_NODATA = "insufficient_data";

    public WeeklyReport analyze(WeeklyDataset dataset) {
        List<MetricAnalysis> metricAnalyses = analyzeMetrics(dataset);
        List<PatternFinding> patternFindings = detectPatterns(dataset, metricAnalyses);
        ProgressEvaluation evaluation = evaluateProgress(metricAnalyses, patternFindings);
        AnalysisSummary summary = buildSummary(dataset, metricAnalyses, evaluation);
        NextWeekRecommendation recommendation = deriveRecommendation(patternFindings, summary, evaluation);
        String insightMarkdown = buildInsightMarkdown(summary, metricAnalyses, patternFindings, evaluation);
        String periodLabel = dataset.weekStart().format(DateTimeFormatter.ofPattern("MM/dd"))
                + " ~ " + dataset.weekEnd().format(DateTimeFormatter.ofPattern("MM/dd"));
        int weekNumber = dataset.weekEnd().get(WeekFields.of(Locale.CHINA).weekOfYear());
        return new WeeklyReport(periodLabel, weekNumber, summary, metricAnalyses,
                patternFindings, evaluation, recommendation, insightMarkdown);
    }

    private List<MetricAnalysis> analyzeMetrics(WeeklyDataset dataset) {
        List<MetricAnalysis> results = new ArrayList<>();
        List<Double> weights = extract(dataset, DailySnapshot::weightKg, BigDecimal::doubleValue);
        if (countNonNull(weights) >= 2) {
            double mean = meanOf(weights);
            double var = computeVariance(weights);
            Double slope = computeSlope(weights);
            String trend = classifyTrend(slope, var, weights);
            results.add(new MetricAnalysis("weight", weights, mean, var, slope, trend,
                    min(weights), max(weights), insightForWeight(trend, slope)));
        }
        List<Double> completions = extract(dataset, DailySnapshot::taskCompletionRate, Integer::doubleValue);
        if (countNonNull(completions) >= 2) {
            double mean = meanOf(completions);
            double var = computeVariance(completions);
            Double slope = computeSlope(completions);
            String trend = classifyTrend(slope, var, completions);
            results.add(new MetricAnalysis("completion_rate", completions, mean, var, slope, trend,
                    max(completions), min(completions),
                    "Avg " + String.format("%.0f%%", mean) + " trend " + trend));
        }
        List<Double> cals = extract(dataset, DailySnapshot::caloriesConsumed, BigDecimal::doubleValue);
        if (countNonNull(cals) >= 2) {
            double mean = meanOf(cals);
            results.add(new MetricAnalysis("calories", cals, mean, 0, null, TREND_STB, null, null,
                    "Avg " + String.format("%.0f", mean) + " kcal"));
        }
        return results;
    }

    private List<PatternFinding> detectPatterns(WeeklyDataset dataset, List<MetricAnalysis> metrics) {
        List<PatternFinding> findings = new ArrayList<>();
        List<DailySnapshot> days = dataset.days();
        if (days.size() < 4) return findings;

        // Weekend vs weekday pattern
        var wd = days.stream().filter(d -> d.date().getDayOfWeek().getValue() < 6
                && d.taskCompletionRate() != null).mapToInt(DailySnapshot::taskCompletionRate).average();
        var we = days.stream().filter(d -> d.date().getDayOfWeek().getValue() >= 6
                && d.taskCompletionRate() != null).mapToInt(DailySnapshot::taskCompletionRate).average();
        if (wd.isPresent() && we.isPresent() && wd.getAsDouble() - we.getAsDouble() > 20) {
            findings.add(new PatternFinding("weekend_decline",
                    "Weekend completion " + String.format("%.0f", wd.getAsDouble() - we.getAsDouble()) + "% lower",
                    0.7, "WD " + String.format("%.0f", wd.getAsDouble()) + "% WE " + String.format("%.0f", we.getAsDouble()) + "%",
                    "Reduce weekend difficulty"));
        }
        // Exercise gaps
        long gaps = days.stream().filter(d -> d.exerciseMinutes() != null && d.exerciseMinutes() == 0).count();
        if (gaps >= 3) {
            findings.add(new PatternFinding("exercise_gap",
                    "No exercise " + gaps + "/" + days.size() + " days", 0.65,
                    "Zero exercise on " + gaps + " days", "Start with 5-min walk"));
        }
        return findings;
    }

    private ProgressEvaluation evaluateProgress(List<MetricAnalysis> metrics, List<PatternFinding> patterns) {
        long imp = metrics.stream().filter(m -> TREND_IMP.equals(m.trend())).count();
        long dec = metrics.stream().filter(m -> TREND_DEC.equals(m.trend())).count();
        long patPos = patterns.stream().filter(p -> p.patternType().contains("stronger")).count();
        long patNeg = patterns.stream().filter(p -> p.patternType().contains("gap")
                || p.patternType().contains("decline")).count();
        boolean onTrack = imp >= dec && patPos >= patNeg;
        String assess = onTrack ? "on_track" : "needs_attention";
        return new ProgressEvaluation(onTrack, assess,
                imp + " improving " + dec + " declining",
                patNeg > 0 ? "Pattern " + patNeg : "None",
                imp > 0 ? "Improving" : "Stable");
    }

    private AnalysisSummary buildSummary(WeeklyDataset dataset, List<MetricAnalysis> metrics, ProgressEvaluation ev) {
        int comp = dataset.days().stream().filter(d -> d.completedCount() != null)
                .mapToInt(DailySnapshot::completedCount).sum();
        int total = dataset.days().stream().filter(d -> d.taskCount() != null)
                .mapToInt(DailySnapshot::taskCount).sum();
        double avgComp = metrics.stream().filter(m -> "completion_rate".equals(m.metricName()))
                .findFirst().map(MetricAnalysis::mean).orElse(0.0);
        double cons = metrics.stream().filter(m -> "completion_rate".equals(m.metricName()))
                .findFirst().map(m -> computeConsistency(m.dailyValues())).orElse(0.5);
        return new AnalysisSummary(ev.onTrack() ? "On track" : "Needs adj", ev.assessment(),
                cons, comp, total, Math.round(avgComp * 10) / 10.0,
                "Done " + comp + "/" + total);
    }

    private NextWeekRecommendation deriveRecommendation(List<PatternFinding> patterns,
                                                         AnalysisSummary summary, ProgressEvaluation ev) {
        boolean needsAdj = !ev.onTrack() || patterns.stream().anyMatch(
                p -> "exercise_gap".equals(p.patternType()) || "weekend_decline".equals(p.patternType()));
        return new NextWeekRecommendation(
                needsAdj ? "Adjust plan" : "Maintain",
                needsAdj ? "Lower difficulty" : "Continue current",
                needsAdj, ev.primaryRisk(),
                ev.onTrack() ? "Nice work!" : "You got this!");
    }

    private String buildInsightMarkdown(AnalysisSummary summary, List<MetricAnalysis> metrics,
                                         List<PatternFinding> patterns, ProgressEvaluation ev) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Weekly Report\n\n");
        sb.append("**").append(summary.headline()).append("**\n");
        sb.append("Consistency: ").append(String.format("%.2f", summary.consistencyScore())).append("\n");
        sb.append("Completed: ").append(summary.totalCompletedTasks()).append("/")
                .append(summary.totalTasks()).append("\n\n");
        for (MetricAnalysis m : metrics) {
            sb.append("### ").append(m.metricName()).append("\n");
            sb.append("- Trend: ").append(m.trend()).append("\n");
            if (m.slope() != null) sb.append("- Rate: ").append(String.format("%+.3f", m.slope())).append("/day\n");
            sb.append("- ").append(m.insight()).append("\n\n");
        }
        for (PatternFinding p : patterns) {
            sb.append("- ").append(p.description()).append("\n");
            sb.append("  -> ").append(p.suggestedAction()).append("\n");
        }
        sb.append("\nAssessment: ").append(ev.assessment());
        return sb.toString();
    }

    // --- Helpers ---

    private static <T, R> List<R> extract(WeeklyDataset ds, java.util.function.Function<DailySnapshot, T> getter,
                                            java.util.function.Function<T, R> converter) {
        return ds.days().stream().map(d -> {
            T val = getter.apply(d);
            return val != null ? converter.apply(val) : null;
        }).collect(Collectors.toList());
    }

    private static long countNonNull(List<Double> vals) {
        return vals.stream().filter(Objects::nonNull).count();
    }

    private static double meanOf(List<Double> vals) {
        return vals.stream().filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private static Double min(List<Double> vals) {
        return vals.stream().filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
    }

    private static Double max(List<Double> vals) {
        return vals.stream().filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
    }

    private static String insightForWeight(String trend, Double slope) {
        if (TREND_NODATA.equals(trend)) return "Insufficient data";
        if (TREND_VOL.equals(trend)) return "High fluctuation";
        if (TREND_STB.equals(trend)) return "Stable weight";
        if (slope == null) return "Monitoring";
        double weekly = -slope * 7;
        return "Weekly change ~" + String.format("%.2f", Math.abs(weekly)) + " kg";
    }

    public static Double computeSlope(List<Double> values) {
        int n = 0;
        for (Double v : values) { if (v != null) n++; }
        if (n < 3) return null;
        double sx = 0, sy = 0, sxy = 0, sx2 = 0;
        int idx = 0;
        for (Double v : values) {
            if (v != null) { sx += idx; sy += v; sxy += idx * v; sx2 += idx * idx; }
            idx++;
        }
        double d = n * sx2 - sx * sx;
        return Math.abs(d) < 1e-10 ? null : (n * sxy - sx * sy) / d;
    }

    public static double computeVariance(List<Double> values) {
        double[] f = values.stream().filter(Objects::nonNull).mapToDouble(Double::doubleValue).toArray();
        if (f.length < 2) return 0;
        double m = 0; for (double v : f) m += v; m /= f.length;
        double v = 0; for (double x : f) v += Math.pow(x - m, 2);
        return v / f.length;
    }

    public static String classifyTrend(Double slope, Double variance, List<Double> values) {
        long n = values.stream().filter(Objects::nonNull).count();
        if (n < 2) return TREND_NODATA;
        if (variance != null && variance > 0.5) return TREND_VOL;
        if (slope == null) return TREND_STB;
        if (slope > 0.05) return TREND_IMP;
        if (slope < -0.05) return TREND_DEC;
        return TREND_STB;
    }

    public static double computeConsistency(List<Double> values) {
        double[] r = values.stream().filter(Objects::nonNull).mapToDouble(Double::doubleValue).toArray();
        if (r.length < 2) return 0.5;
        double m = 0; for (double x : r) m += x; m /= r.length;
        if (m < 0.01) return 0;
        double s = 0; for (double x : r) s += Math.pow(x - m, 2);
        return 1.0 / (1.0 + Math.sqrt(s / r.length) / m);
    }
}
