package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.enums.ApplicationStatus;
import com.hcmut.bkjob.enums.UserStatus;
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

    @Query("""
        SELECT apply.job.industry.name, COUNT(apply) as applyCount
        FROM Application apply
        WHERE apply.createdAt >= :fromDate
        GROUP BY apply.job.industry.id, apply.job.industry.name
    """)
    List<Object[]> getTopAppliedIndustries(Instant fromDate, Pageable pageable);


    long countByStatusAndCreatedAtBefore(ApplicationStatus status, Instant createdAt);
    long countByCreatedAtAfter(Instant createdAt);
    long countByUpdatedAtAfterAndStatus(Instant updatedAtAfter, ApplicationStatus status);
}