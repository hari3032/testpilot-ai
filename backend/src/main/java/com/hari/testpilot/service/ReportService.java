package com.hari.testpilot.service;

import com.hari.testpilot.dto.ReportDto;
import com.hari.testpilot.entity.Defect;
import com.hari.testpilot.entity.TestExecution;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.ProjectRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import com.hari.testpilot.repository.TestExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * QA metrics/reports. Aggregation is done with JPQL GROUP BY queries where
 * possible and Java streams for date bucketing (demo-scale data).
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ProjectRepository projects;
    private final TestCaseRepository testCases;
    private final DefectRepository defects;
    private final TestExecutionRepository executions;

    public ReportService(ProjectRepository projects, TestCaseRepository testCases,
                         DefectRepository defects, TestExecutionRepository executions) {
        this.projects = projects;
        this.testCases = testCases;
        this.defects = defects;
        this.executions = executions;
    }

    public ReportDto.Summary summary() {
        long totalProjects = projects.count();
        long totalTestCases = testCases.count();
        long totalDefects = defects.count();
        long passed = testCases.countByStatusIgnoreCase("Pass");
        long failed = testCases.countByStatusIgnoreCase("Fail");
        long blocked = testCases.countByStatusIgnoreCase("Blocked");
        long notRun = testCases.countByStatusIgnoreCase("Not Run");
        long executed = passed + failed + blocked;
        double passRate = executed == 0 ? 0.0 : round1(passed * 100.0 / executed);

        long closedDefects = defects.countByStatusIgnoreCase("Closed");
        long openDefects = totalDefects - closedDefects;
        long productionDefects = defects.countByFoundInPhaseIgnoreCase("Production");
        long reopenedDefects = defects.countByStatusIgnoreCase("Reopened");

        double densityPerProject = totalProjects == 0 ? 0.0
                : round1((double) totalDefects / totalProjects);
        double densityPer100 = totalTestCases == 0 ? 0.0
                : round1(totalDefects * 100.0 / totalTestCases);
        // Defect leakage = defects that escaped to Production / all defects.
        double leakage = totalDefects == 0 ? 0.0
                : round1(productionDefects * 100.0 / totalDefects);
        double reopenedRate = totalDefects == 0 ? 0.0
                : round1(reopenedDefects * 100.0 / totalDefects);

        return new ReportDto.Summary(totalProjects, totalTestCases, totalDefects,
                passed, failed, blocked, notRun, passRate,
                openDefects, closedDefects, densityPerProject, densityPer100,
                leakage, reopenedRate,
                "Defect leakage % = defects found in Production (foundInPhase) / total defects. "
                        + "Reopened rate is reported separately as a fix-quality indicator.");
    }

    public ReportDto.ModulePassRateReport modulePassRate() {
        List<ReportDto.ModulePassRate> modules = new ArrayList<>();
        for (Object[] row : testCases.moduleStats()) {
            String module = String.valueOf(row[0]);
            long total = ((Number) row[1]).longValue();
            long passed = row[2] == null ? 0 : ((Number) row[2]).longValue();
            double rate = total == 0 ? 0.0 : round1(passed * 100.0 / total);
            modules.add(new ReportDto.ModulePassRate(module, total, passed, rate));
        }
        return new ReportDto.ModulePassRateReport(modules);
    }

    /** Open defects bucketed by age: 0-3, 4-7, 8-14, 15+ days since creation. */
    public ReportDto.DefectAgeing defectAgeing() {
        Map<String, Long> buckets = new LinkedHashMap<>();
        buckets.put("0-3 days", 0L);
        buckets.put("4-7 days", 0L);
        buckets.put("8-14 days", 0L);
        buckets.put("15+ days", 0L);

        LocalDate today = LocalDate.now();
        long totalOpen = 0;
        for (Defect d : defects.findAll()) {
            if ("Closed".equalsIgnoreCase(d.getStatus())) continue;
            totalOpen++;
            LocalDate created = d.getCreatedAt() == null
                    ? today : d.getCreatedAt().toLocalDate();
            long ageDays = Math.max(0, ChronoUnit.DAYS.between(created, today));
            String bucket = ageDays <= 3 ? "0-3 days"
                    : ageDays <= 7 ? "4-7 days"
                    : ageDays <= 14 ? "8-14 days" : "15+ days";
            buckets.merge(bucket, 1L, Long::sum);
        }
        return new ReportDto.DefectAgeing(buckets, totalOpen);
    }

    /** Executions per day for the last 14 days (including today), pass/fail/blocked. */
    public ReportDto.ExecutionTrendReport executionTrend() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(13);
        Map<LocalDate, long[]> byDay = new LinkedHashMap<>(); // [passed, failed, blocked]
        for (int i = 0; i < 14; i++) {
            byDay.put(start.plusDays(i), new long[3]);
        }
        List<TestExecution> recent =
                executions.findByExecutedAtAfterOrderByExecutedAtAsc(start.atStartOfDay());
        for (TestExecution e : recent) {
            if (e.getExecutedAt() == null) continue;
            long[] counts = byDay.get(e.getExecutedAt().toLocalDate());
            if (counts == null) continue;
            if ("Pass".equalsIgnoreCase(e.getStatus())) counts[0]++;
            else if ("Fail".equalsIgnoreCase(e.getStatus())) counts[1]++;
            else if ("Blocked".equalsIgnoreCase(e.getStatus())) counts[2]++;
        }
        List<ReportDto.ExecutionTrendDay> days = new ArrayList<>();
        byDay.forEach((date, counts) -> days.add(new ReportDto.ExecutionTrendDay(
                date.toString(), counts[0], counts[1], counts[2],
                counts[0] + counts[1] + counts[2])));
        return new ReportDto.ExecutionTrendReport(days);
    }

    public ReportDto.SeverityDistribution severityDistribution() {
        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (String severity : List.of("Critical", "Major", "Minor", "Trivial")) {
            bySeverity.put(severity, 0L);
        }
        for (Object[] row : defects.severityStats()) {
            String severity = row[0] == null ? "Major" : String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            bySeverity.merge(severity, count, Long::sum);
        }
        return new ReportDto.SeverityDistribution(bySeverity, defects.count());
    }

    static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
