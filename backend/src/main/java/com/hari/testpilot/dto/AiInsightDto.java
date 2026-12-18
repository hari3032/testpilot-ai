package com.hari.testpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AiInsightDto {

    private AiInsightDto() {}

    // ---- Generate test cases ----
    public record GenerateRequest(
            @NotBlank(message = "Requirement is required") @Size(max = 2000) String requirement) {}

    public record GeneratedTestCase(String title, String type, String priority,
                                    String steps, String expectedResult) {}

    public record GenerateResponse(String mode, List<GeneratedTestCase> testCases) {}

    // ---- Duplicate defect check ----
    public record DuplicateRequest(
            @NotBlank(message = "Title is required") @Size(max = 500) String title,
            @Size(max = 2000) String description) {}

    public record DuplicateMatch(Long defectId, String title, double similarity) {}

    public record DuplicateResponse(String mode, List<DuplicateMatch> duplicates) {}

    // ---- Severity suggestion ----
    public record SeverityRequest(
            @NotBlank(message = "Title is required") @Size(max = 500) String title,
            @Size(max = 2000) String description) {}

    public record SeverityResponse(String mode, String severity, String priority, String reason) {}

    // ---- Risky modules ----
    public record RiskyModule(String module, double riskScore, String reason) {}

    public record RiskyModulesResponse(String mode, List<RiskyModule> modules) {}

    // ---- Sprint risk ----
    public record SprintRiskResponse(String mode, Long sprintId, String riskLevel,
                                     String summary, List<String> recommendations) {}
}
