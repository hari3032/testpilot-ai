package com.hari.testpilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "defects")
public class Defect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 80)
    private String module;

    /** Critical / Major / Minor / Trivial */
    @Column(length = 20)
    private String severity = "Major";

    /** High / Medium / Low */
    @Column(length = 20)
    private String priority = "Medium";

    /** Bug life cycle: New -> Assigned -> Open -> Fixed -> Retest -> Closed / Reopened */
    @Column(nullable = false, length = 20)
    private String status = "New";

    @Column(length = 80)
    private String reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_case_id")
    private TestCase linkedTestCase;

    /** Phase where the defect was found: Testing / UAT / Production.
        Production defects count as defect leakage in reports. */
    @Column(length = 20)
    private String foundInPhase = "Testing";

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Defect() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public TestCase getLinkedTestCase() { return linkedTestCase; }
    public void setLinkedTestCase(TestCase linkedTestCase) { this.linkedTestCase = linkedTestCase; }
    public String getFoundInPhase() { return foundInPhase; }
    public void setFoundInPhase(String foundInPhase) { this.foundInPhase = foundInPhase; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
