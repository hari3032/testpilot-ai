package com.hari.testpilot.controller;

import com.hari.testpilot.dto.SearchDto;
import com.hari.testpilot.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService service;
    public SearchController(SearchService service) { this.service = service; }

    /** GET /api/search?q=cart -> {projects, testCases, defects, stories} (10 each) */
    @GetMapping
    public SearchDto search(@RequestParam(required = false) String q) {
        return service.search(q);
    }
}
