package com.hari.testpilot.dto;

import com.hari.testpilot.entity.AuditLog;

public record AuditLogDto(Long id, String entityType, Long entityId, String action,
                          String oldValue, String newValue, String changedBy,
                          String changedAt, String details) {
    public static AuditLogDto from(AuditLog a) {
        return new AuditLogDto(a.getId(), a.getEntityType(), a.getEntityId(), a.getAction(),
                a.getOldValue(), a.getNewValue(), a.getChangedBy(),
                a.getChangedAt() == null ? null : a.getChangedAt().toString(),
                a.getDetails());
    }
}
