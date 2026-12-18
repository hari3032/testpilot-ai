package com.hari.testpilot.controller;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.TestCaseDto;
import com.hari.testpilot.dto.TestExecutionDto;
import com.hari.testpilot.security.AuthContext;
import com.hari.testpilot.service.TestCaseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-cases")
public class TestCaseController {

    private final TestCaseService service;
    public TestCaseController(TestCaseService service) { this.service = service; }

    @GetMapping
    public PageResponse<TestCaseDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        return service.getAll(search, status, type, projectId, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public TestCaseDto getById(@PathVariable Long id) { return service.getById(id); }

    /** Execution history of one test case (latest first). */
    @GetMapping("/{id}/executions")
    public List<TestExecutionDto> getExecutions(@PathVariable Long id) {
        return service.getExecutions(id);
    }

    @PostMapping
    public ResponseEntity<TestCaseDto> create(@Valid @RequestBody TestCaseDto dto,
                                              HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto, AuthContext.email(request)));
    }

    @PutMapping("/{id}")
    public TestCaseDto update(@PathVariable Long id, @Valid @RequestBody TestCaseDto dto,
                              HttpServletRequest request) {
        return service.update(id, dto, AuthContext.email(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        service.delete(id, AuthContext.email(request));
        return ResponseEntity.noContent().build();
    }
}
