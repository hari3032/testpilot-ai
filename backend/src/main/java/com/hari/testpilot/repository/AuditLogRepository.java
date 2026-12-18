package com.hari.testpilot.repository;

import com.hari.testpilot.entity.AuditLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByEntityTypeIgnoreCaseAndEntityIdOrderByChangedAtDesc(String entityType, Long entityId);
    List<AuditLog> findByEntityTypeIgnoreCaseOrderByChangedAtDesc(String entityType);
    List<AuditLog> findAllByOrderByChangedAtDesc(Pageable pageable);
}
