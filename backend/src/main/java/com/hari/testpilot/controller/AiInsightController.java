package com.hari.testpilot.controller;

import com.hari.testpilot.dto.AiInsightDto;
import com.hari.testpilot.service.AiInsightService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI insight endpoints (chat lives in AiChatController).
 * Every response includes mode: "spring-ai" or "built-in-fallback".
 */
@RestController
@RequestMapping("/api/ai")
public class AiInsightController {

    private final AiInsightService service;
    public AiInsightController(AiInsightService service) { this.service = service; }

    @PostMapping("/generate-test-cases")
    public AiInsightDto.GenerateResponse generateTestCases(
            @Valid @RequestBody AiInsightDto.GenerateRequest request) {
        return service.generateTestCases(request.requirement());
    }

    @PostMapping("/duplicate-check")
    public AiInsightDto.DuplicateResponse duplicateCheck(
            @Valid @RequestBody AiInsightDto.DuplicateRequest request) {
        return service.duplicateCheck(request.title(), request.description());
    }

    @PostMapping("/severity")
    public AiInsightDto.SeverityResponse severity(
            @Valid @RequestBody AiInsightDto.SeverityRequest request) {
        return service.suggestSeverity(request.title(), request.description());
    }

    @GetMapping("/risky-modules")
    public AiInsightDto.RiskyModulesResponse riskyModules() {
        return service.riskyModules();
    }

    @GetMapping("/sprint-risk")
    public AiInsightDto.SprintRiskResponse sprintRisk(
            @RequestParam(required = false) Long sprintId) {
        return service.sprintRisk(sprintId);
    }
}
