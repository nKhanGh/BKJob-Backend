package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.JobView;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface JobViewRepository extends JpaRepository<JobView, UUID> {

    @Query("SELECT j.jobId, COUNT(j) as viewCount " +
            "FROM JobView j " +
            "WHERE j.createdAt >= :fromDate " +
            "GROUP BY j.jobId " +
            "ORDER BY viewCount DESC")
    List<Object[]> findTopViewedJobs(@Param("fromDate") Instant fromDate, Pageable pageable);

    @Query(value = "SELECT DATE(j.created_at) as view_date, COUNT(*) as view_count " +
            "FROM job_view j " +
            "WHERE j.created_at >= :fromDate " +
            "GROUP BY DATE(j.created_at) " +
            "ORDER BY view_date ASC",
            nativeQuery = true)
    List<Object[]> countViewsByDate(@Param("fromDate") Instant fromDate);

    Integer countAllByJobId(UUID jobId);

    Long countByUserIdAndJobIdIn(UUID userId, List<UUID> jobIds);
}