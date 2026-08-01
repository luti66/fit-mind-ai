package com.fitmind.agent;

import com.fitmind.agent.AgentModels.AgentContext;
import com.fitmind.agent.AgentModels.AgentReview;
import com.fitmind.agent.AgentModels.ChatRequest;
import com.fitmind.agent.AgentModels.ChatResponse;
import com.fitmind.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final AgentOrchestrator orchestrator;
    private final AgentContextService contextService;
    private final UUID defaultUserId;

    public AgentController(AgentOrchestrator orchestrator,
                           AgentContextService contextService,
                           UUID defaultUserId) {
        this.orchestrator = orchestrator;
        this.contextService = contextService;
        this.defaultUserId = defaultUserId;
    }

    @GetMapping("/daily-review")
    public ApiResponse<AgentReview> dailyReview() {
        return ApiResponse.ok(orchestrator.dailyReview());
    }

    @GetMapping("/context")
    public ApiResponse<AgentContext> context() {
        return ApiResponse.ok(contextService.build(defaultUserId));
    }

    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ApiResponse.ok(orchestrator.chat(request.message()));
    }
}
