package com.hari.testpilot.controller;

import com.hari.testpilot.dto.DefectDto;
import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.security.AuthContext;
import com.hari.testpilot.service.DefectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/defects")
public class DefectController {

    private final DefectService service;
    public DefectController(DefectService service) { this.service = service; }

    @GetMapping
    public PageResponse<DefectDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        return service.getAll(search, status, severity, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public DefectDto getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public ResponseEntity<DefectDto> create(@Valid @RequestBody DefectDto dto,
                                            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto, AuthContext.email(request)));
    }

    @PutMapping("/{id}")
    public DefectDto update(@PathVariable Long id, @Valid @RequestBody DefectDto dto,
                            HttpServletRequest request) {
        return service.update(id, dto, AuthContext.email(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        service.delete(id, AuthContext.email(request));
        return ResponseEntity.noContent().build();
    }
}
