package com.hari.testpilot.service;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.TestCaseDto;
import com.hari.testpilot.dto.TestExecutionDto;
import com.hari.testpilot.entity.Project;
import com.hari.testpilot.entity.TestCase;
import com.hari.testpilot.entity.TestExecution;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.ProjectRepository;
import com.hari.testpilot.repository.TestCaseRepository;
import com.hari.testpilot.repository.TestExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TestCaseService {

    private final TestCaseRepository repository;
    private final ProjectRepository projectRepository;
    private final TestExecutionRepository executions;
    private final AuditService auditService;

    public TestCaseService(TestCaseRepository repository, ProjectRepository projectRepository,
                           TestExecutionRepository executions, AuditService auditService) {
        this.repository = repository;
        this.projectRepository = projectRepository;
        this.executions = executions;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<TestCaseDto> getAll(String search, String status, String type,
                                            Long projectId, int page, int size,
                                            String sortBy, String direction) {
        return PageResponse.from(
                repository.search(PageableHelper.clean(search), PageableHelper.clean(status),
                        PageableHelper.clean(type), projectId,
                        PageableHelper.of(page, size, sortBy, direction,
                                PageableHelper.TEST_CASE_SORTS)),
                TestCaseDto::from);
    }

    @Transactional(readOnly = true)
    public TestCaseDto getById(Long id) { return TestCaseDto.from(find(id)); }

    @Transactional(readOnly = true)
    public List<TestExecutionDto> getExecutions(Long testCaseId) {
        find(testCaseId); // 404 if the test case does not exist
        return executions.findByTestCaseIdOrderByExecutedAtDesc(testCaseId)
                .stream().map(TestExecutionDto::from).toList();
    }

    public TestCaseDto create(TestCaseDto dto, String changedBy) {
        TestCase t = new TestCase();
        apply(dto, t);
        TestCase saved = repository.save(t);
        auditService.record("TEST_CASE", saved.getId(), "CREATED", null, saved.getStatus(),
                changedBy, "Test case '" + saved.getTitle() + "' created");
        return TestCaseDto.from(saved);
    }

    public TestCaseDto update(Long id, TestCaseDto dto, String changedBy) {
        TestCase t = find(id);
        String oldStatus = t.getStatus();
        apply(dto, t);
        t.setUpdatedAt(LocalDateTime.now());
        TestCase saved = repository.save(t);

        // A status change is a test execution: record history + audit trail.
        if (!oldStatus.equalsIgnoreCase(saved.getStatus())) {
            executions.save(new TestExecution(saved.getId(), saved.getStatus(), changedBy,
                    "Status changed from " + oldStatus + " to " + saved.getStatus()));
            auditService.record("TEST_CASE", saved.getId(), "STATUS_CHANGED",
                    oldStatus, saved.getStatus(), changedBy,
                    "Test case '" + saved.getTitle() + "' executed: " + saved.getStatus());
        }
        return TestCaseDto.from(saved);
    }

    public void delete(Long id, String changedBy) {
        TestCase t = find(id);
        String title = t.getTitle();
        repository.delete(t);
        auditService.record("TEST_CASE", id, "DELETED", title, null,
                changedBy, "Test case '" + title + "' deleted");
    }

    private void apply(TestCaseDto dto, TestCase t) {
        t.setTitle(dto.title());
        t.setModule(dto.module());
        t.setPriority(orDefault(dto.priority(), "Medium"));
        t.setType(orDefault(dto.type(), "Functional"));
        t.setSteps(dto.steps());
        t.setExpectedResult(dto.expectedResult());
        t.setStatus(orDefault(dto.status(), "Not Run"));
        if (dto.projectId() != null) {
            Project p = projectRepository.findById(dto.projectId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Project not found with id " + dto.projectId()));
            t.setProject(p);
        } else {
            t.setProject(null);
        }
    }

    private String orDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private TestCase find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id " + id));
    }
}
