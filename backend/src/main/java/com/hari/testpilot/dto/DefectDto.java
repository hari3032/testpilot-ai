package com.hari.testpilot.dto;

import com.hari.testpilot.entity.Defect;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DefectDto(Long id,
                        @NotBlank(message = "Defect title is required") @Size(max = 160) String title,
                        @Size(max = 2000) String description,
                        String module, String severity, String priority, String status,
                        String reportedBy, Long linkedTestCaseId, String linkedTestCaseTitle,
                        String foundInPhase, String createdAt, String updatedAt) {
    public static DefectDto from(Defect d) {
        return new DefectDto(d.getId(), d.getTitle(), d.getDescription(), d.getModule(),
                d.getSeverity(), d.getPriority(), d.getStatus(), d.getReportedBy(),
                d.getLinkedTestCase() == null ? null : d.getLinkedTestCase().getId(),
                d.getLinkedTestCase() == null ? null : d.getLinkedTestCase().getTitle(),
                d.getFoundInPhase(),
                d.getCreatedAt() == null ? null : d.getCreatedAt().toString(),
                d.getUpdatedAt() == null ? null : d.getUpdatedAt().toString());
    }
}
