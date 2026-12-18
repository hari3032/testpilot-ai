package com.hari.testpilot.service;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.SprintDto;
import com.hari.testpilot.entity.Sprint;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.SprintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@Service
@Transactional
public class SprintService {

    private final SprintRepository repository;
    private final AuditService auditService;

    public SprintService(SprintRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<SprintDto> getAll(String search, String status,
                                          int page, int size, String sortBy, String direction) {
        return PageResponse.from(
                repository.search(PageableHelper.clean(search), parseStatus(status, false),
                        PageableHelper.of(page, size, sortBy, direction,
                                PageableHelper.SPRINT_SORTS)),
                SprintDto::from);
    }

    @Transactional(readOnly = true)
    public SprintDto getById(Long id) { return SprintDto.from(find(id)); }

    public SprintDto create(SprintDto dto, String changedBy) {
        Sprint s = new Sprint();
        apply(dto, s);
        Sprint saved = repository.save(s);
        auditService.record("SPRINT", saved.getId(), "CREATED", null, saved.getStatus().name(),
                changedBy, "Sprint '" + saved.getName() + "' created");
        return SprintDto.from(saved);
    }

    public SprintDto update(Long id, SprintDto dto, String changedBy) {
        Sprint s = find(id);
        String oldStatus = s.getStatus().name();
        apply(dto, s);
        s.setUpdatedAt(LocalDateTime.now());
        Sprint saved = repository.save(s);
        if (!oldStatus.equals(saved.getStatus().name())) {
            auditService.record("SPRINT", saved.getId(), "STATUS_CHANGED",
                    oldStatus, saved.getStatus().name(), changedBy,
                    "Sprint '" + saved.getName() + "' status changed");
        }
        return SprintDto.from(saved);
    }

    public void delete(Long id, String changedBy) {
        Sprint s = find(id);
        String name = s.getName();
        repository.delete(s);
        auditService.record("SPRINT", id, "DELETED", name, null,
                changedBy, "Sprint '" + name + "' deleted");
    }

    private void apply(SprintDto dto, Sprint s) {
        s.setName(dto.name());
        s.setGoal(dto.goal());
        s.setStartDate(parseDate(dto.startDate(), "startDate"));
        s.setEndDate(parseDate(dto.endDate(), "endDate"));
        Sprint.Status status = parseStatus(dto.status(), true);
        if (status != null) s.setStatus(status);
        if (s.getStartDate() != null && s.getEndDate() != null
                && s.getEndDate().isBefore(s.getStartDate())) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }
    }

    static Sprint.Status parseStatus(String value, boolean strict) {
        String cleaned = PageableHelper.clean(value);
        if (cleaned == null) return null;
        try {
            return Sprint.Status.valueOf(cleaned.toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException ex) {
            if (strict) {
                throw new IllegalArgumentException("Invalid sprint status '" + value
                        + "'. Allowed: PLANNED, ACTIVE, COMPLETED");
            }
            return null;
        }
    }

    private LocalDate parseDate(String value, String field) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(field + " must be in yyyy-MM-dd format");
        }
    }

    private Sprint find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint not found with id " + id));
    }
}
