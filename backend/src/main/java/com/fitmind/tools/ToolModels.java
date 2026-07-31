package com.fitmind.tools;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.math.BigDecimal;
import java.util.Map;

public final class ToolModels {
    private ToolModels() {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record BmiRequest(
        @JsonProperty(required = true) @JsonPropertyDescription("Height in centimeters, e.g. 174") int heightCm,
        @JsonProperty(required = true) @JsonPropertyDescription("Weight in kilograms, e.g. 85.5") BigDecimal weightKg
    ) {}

    public record BmiResult(
        @JsonPropertyDescription("Calculated BMI value, rounded to 1 decimal") BigDecimal bmi,
        @JsonPropertyDescription("WHO classification category") String category,
        @JsonPropertyDescription("Health advice based on BMI and weight stage") String advice
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CalorieRequest(
        @JsonProperty(required = true) @JsonPropertyDescription("Food name, e.g. 'fried rice', 'apple'") String foodName,
        @JsonProperty(required = true) @JsonPropertyDescription("Amount in grams, e.g. 200") BigDecimal amountGrams
    ) {}

    public record CalorieResult(String foodName, BigDecimal calories, BigDecimal proteinG,
                                 BigDecimal fatG, BigDecimal carbsG, String matchType) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record WeightAnalysisRequest(
        @JsonProperty(required = true) BigDecimal currentWeightKg,
        @JsonProperty(required = true) BigDecimal weekAgoWeightKg,
        @JsonProperty(required = true) BigDecimal monthAgoWeightKg
    ) {}

    public record WeightAnalysisResult(BigDecimal weeklyChangeKg, BigDecimal monthlyChangeKg,
                                        BigDecimal weeklyRateKg, String assessment, String recommendation) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record WeatherRequest(
        @JsonProperty(required = true) String city,
        String date
    ) {}

    public record WeatherResult(String city, String date, String condition, BigDecimal temperatureCelsius,
                                 int humidityPercent, BigDecimal windSpeedKmh,
                                 boolean suitableForOutdoorExercise, String exerciseSuggestion) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ReportRequest(BigDecimal weightKg, BigDecimal bmi, BigDecimal caloriesConsumed,
                                 Integer exerciseMinutes, Integer completionRate,
                                 Integer streakDays, Boolean hasActiveRisks, String notes) {}

    public record ReportResult(String title, String date, String markdownReport, String summary) {}

    public record ToolCallResult(String toolName, boolean success, String summary, Map<String, Object> data) {}
}