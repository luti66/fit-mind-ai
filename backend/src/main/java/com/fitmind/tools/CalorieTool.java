package com.fitmind.tools;

import com.fitmind.tools.ToolModels.CalorieRequest;
import com.fitmind.tools.ToolModels.CalorieResult;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * Calorie estimation tool for Spring AI Function Calling.
 *
 * The LLM calls this tool when the user asks about the calorie
 * and nutritional content of a food item.
 *
 * Uses a built-in food database with keyword-based fallback matching.
 * Reports match type so the LLM knows how reliable the estimate is.
 */
@Component
public class CalorieTool implements Function<CalorieRequest, CalorieResult> {

    private final FitnessToolService service;

    public CalorieTool(FitnessToolService service) {
        this.service = service;
    }

    @Override
    public CalorieResult apply(CalorieRequest request) {
        return service.estimateFood(request.foodName(), request.amountGrams());
    }
}
