package com.hari.testpilot.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Builds a safe Pageable from page/size/sortBy/direction request parameters.
 * sortBy is checked against a whitelist per entity so an unknown field
 * falls back to createdAt instead of crashing the query.
 */
public final class PageableHelper {

    private PageableHelper() {}

    public static Pageable of(int page, int size, String sortBy, String direction,
                              Set<String> allowedSortFields) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, 100);
        String field = (sortBy != null && allowedSortFields.contains(sortBy)) ? sortBy : "createdAt";
        Sort.Direction dir = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(safePage, safeSize, Sort.by(dir, field));
    }

    /** Blank / "All" filter values become null (= no filter in the JPQL queries). */
    public static String clean(String value) {
        if (value == null || value.isBlank() || "All".equalsIgnoreCase(value.trim())) return null;
        return value.trim();
    }

    public static final Set<String> PROJECT_SORTS =
            Set.of("id", "name", "owner", "status", "createdAt", "updatedAt");
    public static final Set<String> TEST_CASE_SORTS =
            Set.of("id", "title", "module", "priority", "type", "status", "createdAt", "updatedAt");
    public static final Set<String> DEFECT_SORTS =
            Set.of("id", "title", "module", "severity", "priority", "status", "createdAt", "updatedAt");
    public static final Set<String> SPRINT_SORTS =
            Set.of("id", "name", "status", "startDate", "endDate", "createdAt", "updatedAt");
    public static final Set<String> STORY_SORTS =
            Set.of("id", "title", "type", "storyPoints", "priority", "assignee", "status",
                    "createdAt", "updatedAt");
}
