package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID>, JpaSpecificationExecutor<Application> {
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

    @Query("""
        SELECT apply.job.recruiter.userId, COUNT(apply) as applyCount
        FROM Application apply
        WHERE apply.createdAt >= :fromDate and apply.createdAt <= :toDate
        GROUP BY apply.job.recruiter.userId
        order by  applyCount DESC
    """)
    List<Object[]> getTopAppliedCompany(Instant fromDate, Instant toDate,  Pageable pageable);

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

    long countByCreatedAtBetween(Instant from, Instant to);

    long countByIdAndCreatedAtBetween(UUID id, Instant fromDate, Instant toDate);

    long countByJob_Recruiter_UserId(UUID userId);
    long countByJob_Recruiter_UserIdAndCreatedAtBetween(UUID userId, Instant fromDate, Instant toDate);

    long countByJob_Recruiter_UserIdAndUpdatedAtAfterAndStatus(UUID userId, Instant updatedAt, ApplicationStatus status);

    long countByJobSeeker_UserId(UUID jobSeekerId);
    long countByJobSeeker_UserIdAndStatus(UUID jobSeekerId, ApplicationStatus status);

    List<Application> findByJobSeeker_UserId(UUID jobSeekerId);
    boolean existsByJobSeeker_UserIdAndJobId(UUID jobSeekerId, UUID jobId);


    @Query("""
    SELECT COUNT(a)
    FROM Application a
    WHERE a.job.recruiter.userId = :recruiterId
""")
    Long countByRecruiter(@Param("recruiterId") UUID recruiterId);
    Long countByJob_Recruiter_UserIdAndStatus(UUID jobSeekerId, ApplicationStatus status);
}