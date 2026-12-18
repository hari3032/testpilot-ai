package com.hari.testpilot.service;

import com.hari.testpilot.dto.PageResponse;
import com.hari.testpilot.dto.StoryDto;
import com.hari.testpilot.entity.Story;
import com.hari.testpilot.exception.ResourceNotFoundException;
import com.hari.testpilot.repository.StoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@Transactional
public class StoryService {

    private final StoryRepository repository;
    private final AuditService auditService;

    public StoryService(StoryRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<StoryDto> getAll(String search, Long sprintId, Long projectId,
                                         String assignee, String status, String type,
                                         int page, int size, String sortBy, String direction) {
        return PageResponse.from(
                repository.search(PageableHelper.clean(search), sprintId, projectId,
                        PageableHelper.clean(assignee),
                        parseStatus(status, false), parseType(type, false),
                        PageableHelper.of(page, size, sortBy, direction,
                                PageableHelper.STORY_SORTS)),
                StoryDto::from);
    }

    @Transactional(readOnly = true)
    public StoryDto getById(Long id) { return StoryDto.from(find(id)); }

    public StoryDto create(StoryDto dto, String changedBy) {
        Story s = new Story();
        apply(dto, s);
        Story saved = repository.save(s);
        auditService.record("STORY", saved.getId(), "CREATED", null, saved.getStatus().name(),
                changedBy, "Story '" + saved.getTitle() + "' created");
        return StoryDto.from(saved);
    }

    public StoryDto update(Long id, StoryDto dto, String changedBy) {
        Story s = find(id);
        String oldStatus = s.getStatus().name();
        apply(dto, s);
        s.setUpdatedAt(LocalDateTime.now());
        Story saved = repository.save(s);
        if (!oldStatus.equals(saved.getStatus().name())) {
            auditService.record("STORY", saved.getId(), "MOVED",
                    oldStatus, saved.getStatus().name(), changedBy,
                    "Story '" + saved.getTitle() + "' moved " + oldStatus
                            + " -> " + saved.getStatus().name());
        }
        return StoryDto.from(saved);
    }

    /** Kanban drag-and-drop: move a card to another board column. */
    public StoryDto move(Long id, String newStatus, String changedBy) {
        Story s = find(id);
        Story.Status target = parseStatus(newStatus, true);
        String oldStatus = s.getStatus().name();
        s.setStatus(target);
        s.setUpdatedAt(LocalDateTime.now());
        Story saved = repository.save(s);
        if (!oldStatus.equals(target.name())) {
            auditService.record("STORY", saved.getId(), "MOVED",
                    oldStatus, target.name(), changedBy,
                    "Story '" + saved.getTitle() + "' moved " + oldStatus
                            + " -> " + target.name());
        }
        return StoryDto.from(saved);
    }

    public void delete(Long id, String changedBy) {
        Story s = find(id);
        String title = s.getTitle();
        repository.delete(s);
        auditService.record("STORY", id, "DELETED", title, null,
                changedBy, "Story '" + title + "' deleted");
    }

    private void apply(StoryDto dto, Story s) {
        s.setTitle(dto.title());
        s.setDescription(dto.description());
        Story.Type type = parseType(dto.type(), true);
        if (type != null) s.setType(type);
        s.setStoryPoints(dto.storyPoints() == null ? 0 : dto.storyPoints());
        s.setPriority(dto.priority() == null || dto.priority().isBlank()
                ? "Medium" : dto.priority());
        s.setAssignee(dto.assignee());
        Story.Status status = parseStatus(dto.status(), true);
        if (status != null) s.setStatus(status);
        s.setSprintId(dto.sprintId());
        s.setProjectId(dto.projectId());
    }

    static Story.Status parseStatus(String value, boolean strict) {
        String cleaned = PageableHelper.clean(value);
        if (cleaned == null) {
            if (strict && value != null && !value.isBlank()) {
                throw new IllegalArgumentException("Invalid story status '" + value + "'");
            }
            return null;
        }
        try {
            return Story.Status.valueOf(cleaned.toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException ex) {
            if (strict) {
                throw new IllegalArgumentException("Invalid story status '" + value
                        + "'. Allowed: TODO, IN_PROGRESS, IN_REVIEW, DONE");
            }
            return null;
        }
    }

    static Story.Type parseType(String value, boolean strict) {
        String cleaned = PageableHelper.clean(value);
        if (cleaned == null) return null;
        try {
            return Story.Type.valueOf(cleaned.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            if (strict) {
                throw new IllegalArgumentException("Invalid story type '" + value
                        + "'. Allowed: STORY, TASK, BUG");
            }
            return null;
        }
    }

    private Story find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id " + id));
    }
}
