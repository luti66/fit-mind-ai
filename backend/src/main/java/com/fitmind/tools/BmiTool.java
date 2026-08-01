package com.fitmind.tools;

import com.fitmind.tools.ToolModels.BmiRequest;
import com.fitmind.tools.ToolModels.BmiResult;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * BMI calculation tool for Spring AI Function Calling.
 *
 * The LLM calls this tool when it needs to calculate a user's BMI.
 * The Request/Response records are Jackson-annotated for automatic
 * JSON schema derivation by Spring AI.
 *
 * Delegates to FitnessToolService for the actual calculation.
 */
@Component
public class BmiTool implements Function<BmiRequest, BmiResult> {

    private final FitnessToolService service;

    public BmiTool(FitnessToolService service) {
        this.service = service;
    }

    @Override
    public BmiResult apply(BmiRequest request) {
        return service.calculateBmi(request.heightCm(), request.weightKg());
    }
}
