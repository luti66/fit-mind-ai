package com.fitmind.tools;

import com.fitmind.tools.ToolModels.WeightAnalysisRequest;
import com.fitmind.tools.ToolModels.WeightAnalysisResult;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * Weight trend analysis tool for Spring AI Function Calling.
 *
 * The LLM calls this tool during daily review or planning to
 * analyze weight trends and detect plateaus, excessive speed, etc.
 *
 * Input: current weight, 7-day-ago weight, 30-day-ago weight.
 * Output: weekly/monthly change, assessment category, recommendation.
 */
@Component
public class WeightAnalysisTool implements Function<WeightAnalysisRequest, WeightAnalysisResult> {

    private final FitnessToolService service;

    public WeightAnalysisTool(FitnessToolService service) {
        this.service = service;
    }

    @Override
    public WeightAnalysisResult apply(WeightAnalysisRequest request) {
        return service.analyzeWeight(
                request.currentWeightKg(),
                request.weekAgoWeightKg(),
                request.monthAgoWeightKg()
        );
    }
}
