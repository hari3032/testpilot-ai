package com.hari.testpilot.service;

import com.hari.testpilot.dto.DashboardDto;
import com.hari.testpilot.repository.DefectRepository;
import com.hari.testpilot.repository.ProjectRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ProjectRepository projects;
    private final TestCaseRepository testCases;
    private final DefectRepository defects;

    public DashboardService(ProjectRepository projects, TestCaseRepository testCases,
                            DefectRepository defects) {
        this.projects = projects;
        this.testCases = testCases;
        this.defects = defects;
    }

    public DashboardDto getDashboard() {
        long total = testCases.count();
        long passed = testCases.countByStatusIgnoreCase("Pass");
        long failed = testCases.countByStatusIgnoreCase("Fail");
        long blocked = testCases.countByStatusIgnoreCase("Blocked");
        long notRun = testCases.countByStatusIgnoreCase("Not Run");
        long executed = passed + failed + blocked;
        double passRate = executed == 0 ? 0.0 : Math.round(passed * 1000.0 / executed) / 10.0;

        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (String severity : List.of("Critical", "Major", "Minor", "Trivial")) {
            bySeverity.put(severity,
                    defects.countBySeverityIgnoreCaseAndStatusNotIgnoreCase(severity, "Closed"));
        }
        long openDefects = bySeverity.values().stream().mapToLong(Long::longValue).sum();

        List<String> activity = new ArrayList<>();
        testCases.findTop5ByOrderByCreatedAtDesc()
                .forEach(t -> activity.add("Test case '" + t.getTitle() + "' is " + t.getStatus()));
        defects.findTop5ByOrderByCreatedAtDesc()
                .forEach(d -> activity.add("Defect '" + d.getTitle() + "' is " + d.getStatus()
                        + " (" + d.getSeverity() + ")"));

        return new DashboardDto(projects.count(), total, passed, failed, blocked, notRun,
                passRate, defects.count(), openDefects, bySeverity,
                activity.stream().limit(8).toList());
    }
}
