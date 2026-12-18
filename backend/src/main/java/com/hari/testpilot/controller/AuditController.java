package com.hari.testpilot.controller;

import com.hari.testpilot.dto.AuditLogDto;
import com.hari.testpilot.service.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AuditController {

    private final AuditService service;
    public AuditController(AuditService service) { this.service = service; }

    /** Audit trail, optionally filtered: /api/audit?entityType=DEFECT&entityId=3 */
    @GetMapping("/audit")
    public List<AuditLogDto> getAudit(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId) {
        return service.getAudit(entityType, entityId);
    }

    /** Latest activity across the whole platform: /api/activity?limit=20 */
    @GetMapping("/activity")
    public List<AuditLogDto> getActivity(
            @RequestParam(defaultValue = "20") int limit) {
        return service.getActivity(limit);
    }
}
