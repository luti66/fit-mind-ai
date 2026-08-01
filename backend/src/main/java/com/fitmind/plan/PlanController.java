package com.fitmind.plan;

import com.fitmind.common.ApiResponse;
import com.fitmind.plan.TaskModels.DailyPlan;
import com.fitmind.plan.TaskModels.DailyTask;
import com.fitmind.plan.TaskModels.TaskUpdateRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for plans/tasks. HTTP-only; business logic lives in PlanService.
 */
@RestController
@RequestMapping("/api/plans")
public class PlanController {
    private final PlanService service;

    public PlanController(PlanService service) {
        this.service = service;
    }

    @GetMapping("/today")
    public ApiResponse<DailyPlan> today() {
        return ApiResponse.ok(service.today());
    }

    @PatchMapping("/today/tasks/{id}")
    public ApiResponse<DailyTask> updateTask(@PathVariable UUID id,
                                             @RequestBody TaskUpdateRequest request) {
        return ApiResponse.ok(service.updateTaskStatus(id, request.completed()));
    }
}
