package com.hari.testpilot.dto;

import java.util.List;

public record SearchDto(List<ProjectDto> projects,
                        List<TestCaseDto> testCases,
                        List<DefectDto> defects,
                        List<StoryDto> stories) {}
