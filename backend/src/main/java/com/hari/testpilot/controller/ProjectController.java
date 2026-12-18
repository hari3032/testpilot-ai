package com.hari.testpilot.controller;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.ProjectDto;
import com.hari.testpilot.entity.Role;
import com.hari.testpilot.security.AuthContext;
import com.hari.testpilot.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping
    public PageResponse<ProjectDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        return service.getAll(search, status, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ProjectDto getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public ResponseEntity<ProjectDto> create(@Valid @RequestBody ProjectDto dto,
                                             HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto, AuthContext.email(request)));
    }

    @PutMapping("/{id}")
    public ProjectDto update(@PathVariable Long id, @Valid @RequestBody ProjectDto dto,
                             HttpServletRequest request) {
        return service.update(id, dto, AuthContext.email(request));
    }

    /** Only ADMIN / QA_LEAD may delete a project. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        AuthContext.requireRole(request, Role.ADMIN, Role.QA_LEAD);
        service.delete(id, AuthContext.email(request));
        return ResponseEntity.noContent().build();
    }
}
