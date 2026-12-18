package com.hari.testpilot.controller;

import com.hari.testpilot.dto.ReportDto;
import com.hari.testpilot.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;
    public ReportController(ReportService service) { this.service = service; }

    @GetMapping("/summary")
    public ReportDto.Summary summary() { return service.summary(); }

    @GetMapping("/module-pass-rate")
    public ReportDto.ModulePassRateReport modulePassRate() { return service.modulePassRate(); }

    @GetMapping("/defect-ageing")
    public ReportDto.DefectAgeing defectAgeing() { return service.defectAgeing(); }

    @GetMapping("/execution-trend")
    public ReportDto.ExecutionTrendReport executionTrend() { return service.executionTrend(); }

    @GetMapping("/severity-distribution")
    public ReportDto.SeverityDistribution severityDistribution() {
        return service.severityDistribution();
    }
}
