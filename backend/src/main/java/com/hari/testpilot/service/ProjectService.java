package com.hari.testpilot.service;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.ProjectDto;
import com.hari.testpilot.entity.Project;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository repository;
    private final AuditService auditService;

    public ProjectService(ProjectRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProjectDto> getAll(String search, String status,
                                           int page, int size, String sortBy, String direction) {
        return PageResponse.from(
                repository.search(PageableHelper.clean(search), PageableHelper.clean(status),
                        PageableHelper.of(page, size, sortBy, direction,
                                PageableHelper.PROJECT_SORTS)),
                ProjectDto::from);
    }

    @Transactional(readOnly = true)
    public ProjectDto getById(Long id) { return ProjectDto.from(find(id)); }

    public ProjectDto create(ProjectDto dto, String changedBy) {
        Project p = new Project(dto.name(), dto.description(), dto.owner(),
                dto.status() == null || dto.status().isBlank() ? "Active" : dto.status());
        Project saved = repository.save(p);
        auditService.record("PROJECT", saved.getId(), "CREATED", null, saved.getName(),
                changedBy, "Project '" + saved.getName() + "' created");
        return ProjectDto.from(saved);
    }

    public ProjectDto update(Long id, ProjectDto dto, String changedBy) {
        Project p = find(id);
        String oldStatus = p.getStatus();
        p.setName(dto.name());
        p.setDescription(dto.description());
        p.setOwner(dto.owner());
        if (dto.status() != null && !dto.status().isBlank()) p.setStatus(dto.status());
        p.setUpdatedAt(LocalDateTime.now());
        Project saved = repository.save(p);
        if (!oldStatus.equals(saved.getStatus())) {
            auditService.record("PROJECT", saved.getId(), "STATUS_CHANGED",
                    oldStatus, saved.getStatus(), changedBy,
                    "Project '" + saved.getName() + "' status changed");
        }
        return ProjectDto.from(saved);
    }

    public void delete(Long id, String changedBy) {
        Project p = find(id);
        String name = p.getName();
        repository.delete(p);
        auditService.record("PROJECT", id, "DELETED", name, null,
                changedBy, "Project '" + name + "' deleted");
    }

    private Project find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }
}
