package com.hari.testpilot.service;

import com.hari.testpilot.dto.AuditLogDto;
import com.hari.testpilot.entity.AuditLog;
import com.hari.testpilot.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Writes audit-trail entries and serves the audit / activity feeds. */
@Service
@Transactional
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) { this.repository = repository; }

    public void record(String entityType, Long entityId, String action,
                       String oldValue, String newValue, String changedBy, String details) {
        repository.save(new AuditLog(entityType, entityId, action,
                oldValue, newValue, changedBy, details));
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> getAudit(String entityType, Long entityId) {
        List<AuditLog> result;
        if (entityType != null && !entityType.isBlank() && entityId != null) {
            result = repository.findByEntityTypeIgnoreCaseAndEntityIdOrderByChangedAtDesc(entityType, entityId);
        } else if (entityType != null && !entityType.isBlank()) {
            result = repository.findByEntityTypeIgnoreCaseOrderByChangedAtDesc(entityType);
        } else {
            result = repository.findAllByOrderByChangedAtDesc(PageRequest.of(0, 100));
        }
        return result.stream().map(AuditLogDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> getActivity(int limit) {
        int safeLimit = limit <= 0 ? 20 : Math.min(limit, 100);
        return repository.findAllByOrderByChangedAtDesc(PageRequest.of(0, safeLimit))
                .stream().map(AuditLogDto::from).toList();
    }
}
