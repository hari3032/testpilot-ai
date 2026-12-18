package com.hari.testpilot.dto;

import com.hari.testpilot.entity.TestExecution;

public record TestExecutionDto(Long id, Long testCaseId, String status, String executedBy,
                               String executedAt, String remarks) {
    public static TestExecutionDto from(TestExecution e) {
        return new TestExecutionDto(e.getId(), e.getTestCaseId(), e.getStatus(),
                e.getExecutedBy(),
                e.getExecutedAt() == null ? null : e.getExecutedAt().toString(),
                e.getRemarks());
    }
}
