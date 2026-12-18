package com.hari.testpilot.dto;

import java.util.List;
import java.util.Map;

public final class ReportDto {

    private ReportDto() {}

    public record Summary(long totalProjects, long totalTestCases, long totalDefects,
                          long passed, long failed, long blocked, long notRun,
                          double passRate,
                          long openDefects, long closedDefects,
                          double defectDensityPerProject,
                          double defectDensityPer100TestCases,
                          double defectLeakagePercent,
                          double reopenedRatePercent,
                          String leakageNote) {}

    public record ModulePassRate(String module, long total, long passed, double passRate) {}

    public record DefectAgeing(Map<String, Long> buckets, long totalOpenDefects) {}

    public record ExecutionTrendDay(String date, long passed, long failed, long blocked, long total) {}

    public record SeverityDistribution(Map<String, Long> bySeverity, long totalDefects) {}

    public record ModulePassRateReport(List<ModulePassRate> modules) {}
    public record ExecutionTrendReport(List<ExecutionTrendDay> days) {}
}
