package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    Integer countAllByJobId(UUID jobId);

    Page<Application> findAllByJobId(UUID jobId, Pageable pageable);

    Page<Application> findAllByJobSeeker_UserId(UUID userId, Pageable pageable);

    @Query("SELECT apply.job.id, COUNT(apply) as applyCount " +
            "FROM Application apply " +
            "WHERE apply.createdAt >= :fromDate " +
            "GROUP BY apply.job.id " +
            "ORDER BY applyCount DESC")
    List<Object[]> getTopAppliedJobs(Instant fromDate, Pageable pageable);

    Page<Application> findAllByJob_Recruiter_UserId(UUID userId, Pageable pageable);
}