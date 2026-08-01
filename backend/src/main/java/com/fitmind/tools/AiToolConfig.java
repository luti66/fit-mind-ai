package com.fitmind.tools;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the existing fitness tools as Spring AI ToolCallback beans
 * so the LLM can call them during chat (Function Calling).
 */
@Configuration
public class AiToolConfig {

    @Bean
    public ToolCallback bmiToolCallback(BmiTool tool) {
        return FunctionToolCallback.builder("calculate_bmi", tool)
                .description("Calculate BMI from height (cm) and weight (kg). Returns BMI value, category, and health advice.")
                .inputType(ToolModels.BmiRequest.class)
                .build();
    }

    @Bean
    public ToolCallback calorieToolCallback(CalorieTool tool) {
        return FunctionToolCallback.builder("estimate_calories", tool)
                .description("Estimate calories and nutrition (protein/fat/carbs) for a food item by name and grams.")
                .inputType(ToolModels.CalorieRequest.class)
                .build();
    }

    @Bean
    public ToolCallback weightAnalysisToolCallback(WeightAnalysisTool tool) {
        return FunctionToolCallback.builder("analyze_weight_trend", tool)
                .description("Analyze weight trend from current, week-ago, and month-ago weights. Returns assessment and recommendation.")
                .inputType(ToolModels.WeightAnalysisRequest.class)
                .build();
    }
}
