package com.fitmind.tools;

import com.fitmind.common.ApiResponse;
import com.fitmind.tools.ToolModels.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * REST controller exposing all tools directly via HTTP.
 *
 * This is the secondary access path. The primary path is
 * Spring AI Function Calling (via ToolConfig + ChatClient).
 *
 * Direct REST access is useful for:
 * - Frontend pages that need tool results without an LLM
 * - Debugging and testing individual tools
 * - The daily report scheduler which calls tools programmatically
 */
@RestController
@RequestMapping("/api/tools")
public class ToolController {

    private final FitnessToolService service;

    public ToolController(FitnessToolService service) {
        this.service = service;
    }

    @PostMapping("/bmi")
    public ApiResponse<BmiResult> calculateBmi(@RequestBody BmiRequest request) {
        return ApiResponse.ok(service.calculateBmi(request.heightCm(), request.weightKg()));
    }

    @PostMapping("/calories")
    public ApiResponse<CalorieResult> estimateCalories(@RequestBody CalorieRequest request) {
        return ApiResponse.ok(service.estimateFood(request.foodName(), request.amountGrams()));
    }

    /**
     * Analyze weight trend. Expects current, weekAgo, monthAgo weights.
     */
    @PostMapping("/weight-analysis")
    public ApiResponse<WeightAnalysisResult> analyzeWeight(@RequestBody WeightAnalysisRequest request) {
        return ApiResponse.ok(service.analyzeWeight(
                request.currentWeightKg(),
                request.weekAgoWeightKg(),
                request.monthAgoWeightKg()
        ));
    }

    @PostMapping("/weather")
    public ApiResponse<WeatherResult> queryWeather(@RequestBody WeatherRequest request) {
        return ApiResponse.ok(service.queryWeather(request.city(), request.date()));
    }

    @PostMapping("/report")
    public ApiResponse<ReportResult> generateReport(@RequestBody ReportRequest request) {
        return ApiResponse.ok(service.generateReport(request));
    }

    /**
     * List all available tools with their names and descriptions.
     * Used by frontend for tool discovery.
     */
    @GetMapping("/list")
    public ApiResponse<List<HashMap>> listTools() {
        return ApiResponse.ok(java.util.Arrays.asList(new java.util.HashMap() {{ put("name", "calculate_bmi"); put("description", "Calculate BMI from height and weight"); }},
                new java.util.HashMap() {{ put("name", "estimate_calories"); put("description", "Estimate calories and nutrition for a food item"); }},
                new java.util.HashMap() {{ put("name", "analyze_weight_trend"); put("description", "Analyze weight trend and detect plateaus"); }},
                new java.util.HashMap() {{ put("name", "query_weather"); put("description", "Query weather conditions for a city"); }},
                new java.util.HashMap() {{ put("name", "generate_daily_report"); put("description", "Generate a structured daily report in Markdown"); }}
        ));
    }
}
