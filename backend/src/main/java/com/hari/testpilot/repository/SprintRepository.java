package com.hari.testpilot.repository;

import com.hari.testpilot.entity.Sprint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SprintRepository extends JpaRepository<Sprint, Long> {

    @Query("SELECT s FROM Sprint s WHERE "
            + "(:search IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(COALESCE(s.goal, '')) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:status IS NULL OR s.status = :status)")
    Page<Sprint> search(@Param("search") String search,
                        @Param("status") Sprint.Status status,
                        Pageable pageable);
}
