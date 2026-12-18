package com.hari.testpilot.repository;

import com.hari.testpilot.entity.TestCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    @Query("SELECT t FROM TestCase t WHERE "
            + "(:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(t.module, '')) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:status IS NULL OR LOWER(t.status) = LOWER(:status)) "
            + "AND (:type IS NULL OR LOWER(t.type) = LOWER(:type)) "
            + "AND (:projectId IS NULL OR t.project.id = :projectId)")
    Page<TestCase> search(@Param("search") String search,
                          @Param("status") String status,
                          @Param("type") String type,
                          @Param("projectId") Long projectId,
                          Pageable pageable);

    @Query("SELECT t FROM TestCase t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(t.module, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "ORDER BY t.createdAt DESC")
    List<TestCase> globalSearch(@Param("q") String q, Pageable pageable);

    long countByStatusIgnoreCase(String status);
    List<TestCase> findTop5ByOrderByCreatedAtDesc();

    /** JPQL aggregation for the module pass-rate report: module, total, passed. */
    @Query("SELECT COALESCE(t.module, 'General'), COUNT(t), "
            + "SUM(CASE WHEN LOWER(t.status) = 'pass' THEN 1 ELSE 0 END) "
            + "FROM TestCase t GROUP BY t.module ORDER BY COUNT(t) DESC")
    List<Object[]> moduleStats();
}
