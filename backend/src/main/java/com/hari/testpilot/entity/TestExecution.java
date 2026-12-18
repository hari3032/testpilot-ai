package com.hari.testpilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One execution of a test case - recorded whenever its status changes. */
@Entity
@Table(name = "test_executions")
public class TestExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long testCaseId;

    /** Pass / Fail / Blocked / Not Run */
    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 160)
    private String executedBy;

    private LocalDateTime executedAt = LocalDateTime.now();

    @Column(length = 500)
    private String remarks;

    public TestExecution() {}

    public TestExecution(Long testCaseId, String status, String executedBy, String remarks) {
        this.testCaseId = testCaseId;
        this.status = status;
        this.executedBy = executedBy;
        this.remarks = remarks;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTestCaseId() { return testCaseId; }
    public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getExecutedBy() { return executedBy; }
    public void setExecutedBy(String executedBy) { this.executedBy = executedBy; }
    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
