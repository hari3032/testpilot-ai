package com.hari.testpilot.controller;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.StoryDto;
import com.hari.testpilot.security.AuthContext;
import com.hari.testpilot.service.StoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stories")
public class StoryController {

    private final StoryService service;
    public StoryController(StoryService service) { this.service = service; }

    @GetMapping
    public PageResponse<StoryDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long sprintId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String assignee,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        return service.getAll(search, sprintId, projectId, assignee, status, type,
                page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public StoryDto getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public ResponseEntity<StoryDto> create(@Valid @RequestBody StoryDto dto,
                                           HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto, AuthContext.email(request)));
    }

    @PutMapping("/{id}")
    public StoryDto update(@PathVariable Long id, @Valid @RequestBody StoryDto dto,
                           HttpServletRequest request) {
        return service.update(id, dto, AuthContext.email(request));
    }

    /** Kanban move: PATCH /api/stories/{id}/move {"status":"IN_PROGRESS"} */
    @PatchMapping("/{id}/move")
    public StoryDto move(@PathVariable Long id,
                         @Valid @RequestBody StoryDto.MoveRequest moveRequest,
                         HttpServletRequest request) {
        return service.move(id, moveRequest.status(), AuthContext.email(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        service.delete(id, AuthContext.email(request));
        return ResponseEntity.noContent().build();
    }
}
