package com.hari.testpilot.dto;

import com.hari.testpilot.entity.TestCase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TestCaseDto(Long id,
                          @NotBlank(message = "Test case title is required") @Size(max = 160) String title,
                          String module, String priority, String type,
                          @Size(max = 2000) String steps,
                          @Size(max = 1000) String expectedResult,
                          String status, Long projectId, String projectName, String createdAt, String updatedAt) {
    public static TestCaseDto from(TestCase t) {
        return new TestCaseDto(t.getId(), t.getTitle(), t.getModule(), t.getPriority(), t.getType(),
                t.getSteps(), t.getExpectedResult(), t.getStatus(),
                t.getProject() == null ? null : t.getProject().getId(),
                t.getProject() == null ? null : t.getProject().getName(),
                t.getCreatedAt() == null ? null : t.getCreatedAt().toString(),
                t.getUpdatedAt() == null ? null : t.getUpdatedAt().toString());
    }
}
