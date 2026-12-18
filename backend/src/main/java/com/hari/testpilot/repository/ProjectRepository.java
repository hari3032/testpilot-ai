package com.hari.testpilot.repository;

import com.hari.testpilot.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Paged search + filter. Null parameters mean "no filter". */
    @Query("SELECT p FROM Project p WHERE "
            + "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(p.owner, '')) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:status IS NULL OR LOWER(p.status) = LOWER(:status))")
    Page<Project> search(@Param("search") String search,
                         @Param("status") String status,
                         Pageable pageable);

    /** Global search (caller passes PageRequest.of(0, 10) as the limit). */
    @Query("SELECT p FROM Project p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "ORDER BY p.createdAt DESC")
    List<Project> globalSearch(@Param("q") String q, Pageable pageable);
}
