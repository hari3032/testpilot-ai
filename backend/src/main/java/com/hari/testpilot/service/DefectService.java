package com.hari.testpilot.service;

import com.hari.testpilot.dto.DefectDto;
import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.entity.Defect;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class DefectService {

    private final DefectRepository repository;
    private final TestCaseRepository testCaseRepository;
    private final AuditService auditService;

    public DefectService(DefectRepository repository, TestCaseRepository testCaseRepository,
                         AuditService auditService) {
        this.repository = repository;
        this.testCaseRepository = testCaseRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<DefectDto> getAll(String search, String status, String severity,
                                          int page, int size, String sortBy, String direction) {
        return PageResponse.from(
                repository.search(PageableHelper.clean(search), PageableHelper.clean(status),
                        PageableHelper.clean(severity),
                        PageableHelper.of(page, size, sortBy, direction,
                                PageableHelper.DEFECT_SORTS)),
                DefectDto::from);
    }

    @Transactional(readOnly = true)
    public DefectDto getById(Long id) { return DefectDto.from(find(id)); }

    public DefectDto create(DefectDto dto, String changedBy) {
        Defect d = new Defect();
        apply(dto, d);
        Defect saved = repository.save(d);
        auditService.record("DEFECT", saved.getId(), "CREATED", null, saved.getStatus(),
                changedBy, "Defect '" + saved.getTitle() + "' logged ("
                        + saved.getSeverity() + ")");
        return DefectDto.from(saved);
    }

    public DefectDto update(Long id, DefectDto dto, String changedBy) {
        Defect d = find(id);
        String oldStatus = d.getStatus();
        apply(dto, d);
        d.setUpdatedAt(LocalDateTime.now());
        Defect saved = repository.save(d);

        // Bug life-cycle movement is audited (New -> Assigned -> Open -> Fixed
        // -> Retest -> Closed / Reopened).
        if (!oldStatus.equalsIgnoreCase(saved.getStatus())) {
            auditService.record("DEFECT", saved.getId(), "STATUS_CHANGED",
                    oldStatus, saved.getStatus(), changedBy,
                    "Defect '" + saved.getTitle() + "' moved " + oldStatus
                            + " -> " + saved.getStatus());
        }
        return DefectDto.from(saved);
    }

    public void delete(Long id, String changedBy) {
        Defect d = find(id);
        String title = d.getTitle();
        repository.delete(d);
        auditService.record("DEFECT", id, "DELETED", title, null,
                changedBy, "Defect '" + title + "' deleted");
    }

    private void apply(DefectDto dto, Defect d) {
        d.setTitle(dto.title());
        d.setDescription(dto.description());
        d.setModule(dto.module());
        d.setSeverity(orDefault(dto.severity(), "Major"));
        d.setPriority(orDefault(dto.priority(), "Medium"));
        d.setStatus(orDefault(dto.status(), "New"));
        d.setReportedBy(dto.reportedBy());
        d.setFoundInPhase(orDefault(dto.foundInPhase(), "Testing"));
        if (dto.linkedTestCaseId() != null) {
            d.setLinkedTestCase(testCaseRepository.findById(dto.linkedTestCaseId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Test case not found with id " + dto.linkedTestCaseId())));
        } else {
            d.setLinkedTestCase(null);
        }
    }

    private String orDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private Defect find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Defect not found with id " + id));
    }
}
