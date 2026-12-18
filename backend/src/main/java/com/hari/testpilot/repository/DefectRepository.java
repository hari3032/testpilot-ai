package com.hari.testpilot.repository;

import com.hari.testpilot.entity.Defect;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DefectRepository extends JpaRepository<Defect, Long> {

    @Query("SELECT d FROM Defect d WHERE "
            + "(:search IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(d.module, '')) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:status IS NULL OR LOWER(d.status) = LOWER(:status)) "
            + "AND (:severity IS NULL OR LOWER(d.severity) = LOWER(:severity))")
    Page<Defect> search(@Param("search") String search,
                        @Param("status") String status,
                        @Param("severity") String severity,
                        Pageable pageable);

    @Query("SELECT d FROM Defect d WHERE LOWER(d.title) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "ORDER BY d.createdAt DESC")
    List<Defect> globalSearch(@Param("q") String q, Pageable pageable);

    long countByStatusIgnoreCase(String status);
    long countBySeverityIgnoreCaseAndStatusNotIgnoreCase(String severity, String status);
    long countByFoundInPhaseIgnoreCase(String foundInPhase);
    List<Defect> findTop5ByOrderByCreatedAtDesc();

    /** JPQL aggregation for the severity-distribution report: severity, count. */
    @Query("SELECT d.severity, COUNT(d) FROM Defect d GROUP BY d.severity")
    List<Object[]> severityStats();
}
