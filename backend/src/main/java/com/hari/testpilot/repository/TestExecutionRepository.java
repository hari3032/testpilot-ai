package com.hari.testpilot.repository;

import com.hari.testpilot.entity.TestExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TestExecutionRepository extends JpaRepository<TestExecution, Long> {
    List<TestExecution> findByTestCaseIdOrderByExecutedAtDesc(Long testCaseId);
    List<TestExecution> findByExecutedAtAfterOrderByExecutedAtAsc(LocalDateTime after);
}
