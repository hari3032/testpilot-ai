package com.hari.testpilot.repository;

import com.hari.testpilot.entity.Story;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StoryRepository extends JpaRepository<Story, Long> {

    @Query("SELECT s FROM Story s WHERE "
            + "(:search IS NULL OR LOWER(s.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(s.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:sprintId IS NULL OR s.sprintId = :sprintId) "
            + "AND (:projectId IS NULL OR s.projectId = :projectId) "
            + "AND (:assignee IS NULL OR LOWER(COALESCE(s.assignee, '')) LIKE LOWER(CONCAT('%', :assignee, '%'))) "
            + "AND (:status IS NULL OR s.status = :status) "
            + "AND (:type IS NULL OR s.type = :type)")
    Page<Story> search(@Param("search") String search,
                       @Param("sprintId") Long sprintId,
                       @Param("projectId") Long projectId,
                       @Param("assignee") String assignee,
                       @Param("status") Story.Status status,
                       @Param("type") Story.Type type,
                       Pageable pageable);

    @Query("SELECT s FROM Story s WHERE LOWER(s.title) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(s.description, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "ORDER BY s.createdAt DESC")
    List<Story> globalSearch(@Param("q") String q, Pageable pageable);

    List<Story> findBySprintId(Long sprintId);
}
