package com.fitmind.metrics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class HealthMetricModels {
    private HealthMetricModels() {}

    public record MetricPoint(LocalDate date, BigDecimal value) {}
    public record HealthSummary(int heightCm, BigDecimal weightKg, BigDecimal bmi,
                                int completionRate, List<MetricPoint> weightTrend,
                                List<MetricPoint> calorieTrend) {}
}
