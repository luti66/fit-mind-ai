package com.fitmind.memory;

import com.fitmind.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for memory inspection and management.
 * Used for debugging, admin, and demonstration purposes.
 */
@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final AgentMemoryService memoryService;
    private final MemoryPromptProvider promptProvider;
    private final UUID defaultUserId;

    public MemoryController(AgentMemoryService memoryService,
                            MemoryPromptProvider promptProvider,
                            UUID defaultUserId) {
        this.memoryService = memoryService;
        this.promptProvider = promptProvider;
        this.defaultUserId = defaultUserId;
    }

    /**
     * Get the synthesized memory context for a specific Agent task.
     */
    @GetMapping("/context/{contextType}")
    public ApiResponse<MemoryContext> getContext(@PathVariable String contextType) {
        ContextType type = ContextType.valueOf(contextType.toUpperCase());
        MemoryContext ctx = memoryService.buildContext(defaultUserId, type);
        return ApiResponse.ok(ctx);
    }

    /**
     * Get the memory section as it would appear in an LLM prompt.
     */
    @GetMapping("/prompt/{contextType}")
    public ApiResponse<String> getPromptSection(@PathVariable String contextType) {
        ContextType type = ContextType.valueOf(contextType.toUpperCase());
        MemoryContext ctx = memoryService.buildContext(defaultUserId, type);
        String section = promptProvider.buildContextSection(ctx);
        return ApiResponse.ok(section);
    }

    /**
     * Query raw memories by type.
     */
    @GetMapping("/entries")
    public ApiResponse<List<MemoryEntry>> getEntries(
            @RequestParam(required = false) String memoryType,
            @RequestParam(defaultValue = "20") int limit) {
        if (memoryType != null) {
            MemoryType type = MemoryType.valueOf(memoryType.toUpperCase());
            return ApiResponse.ok(memoryService.recallByType(defaultUserId, type, limit));
        }
        MemoryQuery query = MemoryQuery.builder()
                .userId(defaultUserId)
                .limit(limit)
                .build();
        return ApiResponse.ok(memoryService.recall(query));
    }

    /**
     * Store a memory observation manually.
     */
    @PostMapping("/observe")
    public ApiResponse<MemoryEntry> observe(@RequestBody Map<String, Object> body) {
        MemoryType type = MemoryType.valueOf(
                ((String) body.get("memoryType")).toUpperCase());
        String content = (String) body.get("content");
        double importance = body.containsKey("importance")
                ? ((Number) body.get("importance")).doubleValue() : 0.5;
        String source = body.containsKey("source")
                ? (String) body.get("source") : "manual";

        MemoryEntry entry = memoryService.observe(
                defaultUserId, type, content, importance, 0.7, source);
        return ApiResponse.ok(entry);
    }

    /**
     * Run maintenance manually.
     */
    @PostMapping("/maintain")
    public ApiResponse<Map<String, Integer>> runMaintenance() {
        int pruned = memoryService.decayAndPrune(defaultUserId);
        int compressed = memoryService.compress(defaultUserId);
        int purged = memoryService.purgeExpired();
        Map<String, Integer> result = new HashMap<>();
        result.put("pruned", pruned);
        result.put("compressed", compressed);
        result.put("purged", purged);
        return ApiResponse.ok(result);
        
    }

    /**
     * Get memory count for the default user.
     */
    @GetMapping("/count")
    public ApiResponse<Long> count() {
        return ApiResponse.ok(memoryService.countByUser(defaultUserId));
    }
}
