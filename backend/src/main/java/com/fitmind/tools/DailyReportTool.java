package com.fitmind.tools;

import com.fitmind.tools.ToolModels.ReportRequest;
import com.fitmind.tools.ToolModels.ReportResult;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * Daily report generation tool for Spring AI Function Calling.
 *
 * The LLM calls this tool to generate a structured daily report
 * in Markdown format. The report includes body metrics, nutrition,
 * exercise, task completion, and risk notes.
 *
 * This is a deterministic template — not an LLM generation.
 * The Agent provides the data, this tool formats it.
 *
 * The summary field is designed for notification use (e.g. push notification).
 */
@Component
public class DailyReportTool implements Function<ReportRequest, ReportResult> {

    private final FitnessToolService service;

    public DailyReportTool(FitnessToolService service) {
        this.service = service;
    }

    @Override
    public ReportResult apply(ReportRequest request) {
        return service.generateReport(request);
    }
}
