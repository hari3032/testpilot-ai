package com.hari.testpilot.dto;

import com.hari.testpilot.entity.Story;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoryDto(Long id,
                       @NotBlank(message = "Story title is required") @Size(max = 160) String title,
                       @Size(max = 2000) String description,
                       String type,
                       @Min(value = 0, message = "Story points cannot be negative") Integer storyPoints,
                       String priority, String assignee, String status,
                       Long sprintId, Long projectId,
                       String createdAt, String updatedAt) {

    public record MoveRequest(@NotBlank(message = "Status is required") String status) {}

    public static StoryDto from(Story s) {
        return new StoryDto(s.getId(), s.getTitle(), s.getDescription(),
                s.getType() == null ? null : s.getType().name(),
                s.getStoryPoints(), s.getPriority(), s.getAssignee(),
                s.getStatus() == null ? null : s.getStatus().name(),
                s.getSprintId(), s.getProjectId(),
                s.getCreatedAt() == null ? null : s.getCreatedAt().toString(),
                s.getUpdatedAt() == null ? null : s.getUpdatedAt().toString());
    }
}
