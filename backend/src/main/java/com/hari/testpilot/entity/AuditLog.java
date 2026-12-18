package com.hari.testpilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Immutable audit trail entry: who changed what, from what, to what, and when. */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** PROJECT / TEST_CASE / DEFECT / STORY / SPRINT */
    @Column(nullable = false, length = 30)
    private String entityType;

    @Column(nullable = false)
    private Long entityId;

    /** CREATED / UPDATED / DELETED / STATUS_CHANGED / MOVED */
    @Column(nullable = false, length = 30)
    private String action;

    @Column(length = 255)
    private String oldValue;

    @Column(length = 255)
    private String newValue;

    /** Email of the authenticated user who made the change. */
    @Column(length = 160)
    private String changedBy;

    private LocalDateTime changedAt = LocalDateTime.now();

    @Column(length = 500)
    private String details;

    public AuditLog() {}

    public AuditLog(String entityType, Long entityId, String action, String oldValue,
                    String newValue, String changedBy, String details) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.details = details;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
