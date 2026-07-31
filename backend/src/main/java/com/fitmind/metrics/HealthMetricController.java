package com.fitmind.metrics;

import com.fitmind.common.ApiResponse;
import com.fitmind.metrics.HealthMetricModels.HealthSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
public class HealthMetricController {
    private final HealthMetricService service;

    public HealthMetricController(HealthMetricService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public ApiResponse<HealthSummary> summary() {
        return ApiResponse.ok(service.summary());
    }
}
