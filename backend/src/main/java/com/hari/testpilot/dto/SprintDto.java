package com.hari.testpilot.dto;

import com.hari.testpilot.entity.Sprint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SprintDto(Long id,
                        @NotBlank(message = "Sprint name is required") @Size(max = 120) String name,
                        @Size(max = 500) String goal,
                        String startDate, String endDate, String status,
                        String createdAt, String updatedAt) {
    public static SprintDto from(Sprint s) {
        return new SprintDto(s.getId(), s.getName(), s.getGoal(),
                s.getStartDate() == null ? null : s.getStartDate().toString(),
                s.getEndDate() == null ? null : s.getEndDate().toString(),
                s.getStatus() == null ? null : s.getStatus().name(),
                s.getCreatedAt() == null ? null : s.getCreatedAt().toString(),
                s.getUpdatedAt() == null ? null : s.getUpdatedAt().toString());
    }
}
