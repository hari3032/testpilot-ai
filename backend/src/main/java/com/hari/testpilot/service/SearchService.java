package com.hari.testpilot.service;

import com.hari.testpilot.dto.DefectDto;
import com.hari.testpilot.dto.ProjectDto;
import com.hari.testpilot.dto.SearchDto;
import com.hari.testpilot.dto.StoryDto;
import com.hari.testpilot.dto.TestCaseDto;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.ProjectRepository;
import com.hari.testpilot.repository.StoryRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Global search across projects, test cases, defects and stories (max 10 each). */
@Service
@Transactional(readOnly = true)
public class SearchService {

    private final ProjectRepository projects;
    private final TestCaseRepository testCases;
    private final DefectRepository defects;
    private final StoryRepository stories;

    public SearchService(ProjectRepository projects, TestCaseRepository testCases,
                         DefectRepository defects, StoryRepository stories) {
        this.projects = projects;
        this.testCases = testCases;
        this.defects = defects;
        this.stories = stories;
    }

    public SearchDto search(String query) {
        String q = query == null ? "" : query.trim();
        if (q.isBlank()) {
            return new SearchDto(List.of(), List.of(), List.of(), List.of());
        }
        PageRequest limit10 = PageRequest.of(0, 10);
        return new SearchDto(
                projects.globalSearch(q, limit10).stream().map(ProjectDto::from).toList(),
                testCases.globalSearch(q, limit10).stream().map(TestCaseDto::from).toList(),
                defects.globalSearch(q, limit10).stream().map(DefectDto::from).toList(),
                stories.globalSearch(q, limit10).stream().map(StoryDto::from).toList());
    }
}
