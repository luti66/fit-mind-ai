package com.fitmind.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class WeeklyReportModels {
    private WeeklyReportModels() {}

    public record WeeklyDataset(LocalDate weekStart, LocalDate weekEnd, int heightCm,
                                 List<DailySnapshot> days, List<MemoryInsight> insights,
                                 List<String> activeRiskFlags) {}
    public record DailySnapshot(LocalDate date, BigDecimal weightKg, BigDecimal caloriesConsumed,
                                 Integer exerciseMinutes, Integer taskCompletionRate,
                                 String mood, Integer taskCount, Integer completedCount) {}
    public record MemoryInsight(String type, String content, double importance, double confidence) {}

    public record WeeklyReport(String periodLabel, int weekNumber, AnalysisSummary summary,
                                List<MetricAnalysis> metricAnalyses, List<PatternFinding> patternFindings,
                                ProgressEvaluation evaluation, NextWeekRecommendation recommendation,
                                String rawInsightMarkdown) {}
    public record AnalysisSummary(String headline, String overallAssessment, double consistencyScore,
                                   int totalCompletedTasks, int totalTasks,
                                   double avgCompletionRate, String keyObservation) {}
    public record MetricAnalysis(String metricName, List<Double> dailyValues, double mean,
                                  double variance, Double slope, String trend,
                                  Double bestValue, Double worstValue, String insight) {}
    public record PatternFinding(String patternType, String description, double confidence,
                                  String evidence, String suggestedAction) {}
    public record ProgressEvaluation(boolean onTrack, String assessment, String comparisonToLastWeek,
                                      String primaryRisk, String primaryStrength) {}
    public record NextWeekRecommendation(String focusArea, String suggestedChange,
                                          boolean needsPlanAdjustment, String riskToMonitor,
                                          String encouragement) {}

    public static Double computeSlope(List<Double> values) {
        int n = 0;
        for (Double v : values) { if (v != null) n++; }
        if (n < 3) return null;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        int idx = 0;
        for (Double v : values) {
            if (v != null) { sumX += idx; sumY += v; sumXY += idx * v; sumX2 += idx * idx; }
            idx++;
        }
        double denom = n * sumX2 - sumX * sumX;
        if (Math.abs(denom) < 1e-10) return null;
        return (n * sumXY - sumX * sumY) / denom;
    }

    public static double computeVariance(List<Double> values) {
        double[] filtered = values.stream().filter(v -> v != null).mapToDouble(Double::doubleValue).toArray();
        if (filtered.length < 2) return 0;
        double mean = 0;
        for (double v : filtered) mean += v;
        mean /= filtered.length;
        double variance = 0;
        for (double v : filtered) variance += Math.pow(v - mean, 2);
        return variance / filtered.length;
    }

    public static String classifyTrend(Double slope, Double variance, List<Double> values) {
        long nonNull = values.stream().filter(v -> v != null).count();
        if (nonNull < 2) return "insufficient_data";
        if (variance != null && variance > 0.5) return "volatile";
        if (slope == null) return "stable";
        if (slope > 0.05) return "improving";
        if (slope < -0.05) return "declining";
        return "stable";
    }

    public static double computeConsistency(List<Double> completionRates) {
        double[] rates = completionRates.stream().filter(v -> v != null).mapToDouble(Double::doubleValue).toArray();
        if (rates.length < 2) return 0.5;
        double mean = 0;
        for (double r : rates) mean += r;
        mean /= rates.length;
        if (mean < 0.01) return 0;
        double std = 0;
        for (double r : rates) std += Math.pow(r - mean, 2);
        std = Math.sqrt(std / rates.length);
        return 1.0 / (1.0 + std / mean);
    }
}