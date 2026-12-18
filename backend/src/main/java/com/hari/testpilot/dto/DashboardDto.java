package com.hari.testpilot.dto;

import java.util.List;
import java.util.Map;

public record DashboardDto(long totalProjects, long totalTestCases, long passed, long failed,
                           long blocked, long notRun, double passRatePercent,
                           long totalDefects, long openDefects,
                           Map<String, Long> openDefectsBySeverity,
                           List<String> recentActivity) {}
