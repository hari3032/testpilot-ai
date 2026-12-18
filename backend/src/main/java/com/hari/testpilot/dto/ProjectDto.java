package com.hari.testpilot.dto;

import com.hari.testpilot.entity.Project;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectDto(Long id,
                         @NotBlank(message = "Project name is required") @Size(max = 120) String name,
                         @Size(max = 500) String description,
                         @Size(max = 80) String owner,
                         String status,
                         String createdAt, String updatedAt) {
    public static ProjectDto from(Project p) {
        return new ProjectDto(p.getId(), p.getName(), p.getDescription(), p.getOwner(),
                p.getStatus(), p.getCreatedAt() == null ? null : p.getCreatedAt().toString(),
                p.getUpdatedAt() == null ? null : p.getUpdatedAt().toString());
    }
}
