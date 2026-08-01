package com.fitmind.tools;

import com.fitmind.tools.ToolModels.WeatherRequest;
import com.fitmind.tools.ToolModels.WeatherResult;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * Weather query tool for Spring AI Function Calling.
 *
 * The LLM calls this tool when it needs to check weather conditions
 * before recommending outdoor exercise.
 *
 * Currently uses a mock database of Chinese cities.
 * The FitnessToolService handles the query logic,
 * and this class adapts it to the Function<I, O> interface.
 *
 * In production, replace service.queryWeather() with a real API call.
 */
@Component
public class WeatherTool implements Function<WeatherRequest, WeatherResult> {

    private final FitnessToolService service;

    public WeatherTool(FitnessToolService service) {
        this.service = service;
    }

    @Override
    public WeatherResult apply(WeatherRequest request) {
        return service.queryWeather(request.city(), request.date());
    }
}
