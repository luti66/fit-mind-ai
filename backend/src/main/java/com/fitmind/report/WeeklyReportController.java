package com.fitmind.report;

import com.fitmind.common.ApiResponse;
import com.fitmind.report.WeeklyReportModels.WeeklyReport;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class WeeklyReportController {
    private final WeeklyReportAgent agent;
    public WeeklyReportController(WeeklyReportAgent agent) { this.agent = agent; }

    @GetMapping("/weekly/latest")
    public ApiResponse<WeeklyReport> latestWeekly() {
        return ApiResponse.ok(agent.generate(LocalDate.now()));
    }
}