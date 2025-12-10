package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.enums.JobType;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    Page<Job> findByIndustryId(UUID industryId, Pageable pageable);
    List<Job> findByStatusAndApplicationDeadlineAfter(JobStatus status, LocalDate deadline);
    long countByStatusAndApplicationDeadlineAfter(JobStatus status, LocalDate deadline);
    Integer countByIndustryId(UUID industryId);
    List<Job> findByRecruiter_UserId(UUID recruiterId);

    long countByCreatedAtBetween(Instant createdAtAfter, Instant createdAtBefore);
    long countByCreatedAtAfter(Instant createdAtAfter);

    long countByRecruiter_UserId(UUID recruiterId);
    long countByRecruiter_UserIdAndCreatedAtBetween(UUID id, Instant createdAtBefore, Instant createdAtAfter);

    List<Job> findAllByTitleContainingIgnoreCase(String title);


    @Query(value = """
    SELECT BIN_TO_UUID(j.id) FROM jobs j
    WHERE j.status = 'ACTIVE'
      AND (
         (:industryCsv = '' OR FIND_IN_SET(BIN_TO_UUID(j.industry_id), :industryCsv) > 0)
         OR (:jobTypesCsv = '' OR FIND_IN_SET(j.job_type, :jobTypesCsv) > 0)
         OR (:skillsJson = '[]' OR JSON_OVERLAPS(j.skill_required, CAST(:skillsJson AS JSON)))
      )
      AND (:excludeCsv = '' OR FIND_IN_SET(BIN_TO_UUID(j.id), :excludeCsv) = 0)
      AND NOT EXISTS (
         SELECT 1 FROM applies a
         WHERE a.job_id = j.id AND a.job_seeker_id = :userId
      )
""", nativeQuery = true)
    List<String> findRelatedJobIdsForUser(
            @Param("industryCsv") String industryCsv,
            @Param("jobTypesCsv") String jobTypesCsv,
            @Param("skillsJson") String skillsJson,
            @Param("excludeCsv") String excludeCsv,
            @Param("userId") UUID userId
    );

    @Query(value = """
        SELECT j
        FROM Job j 
        WHERE j.industry.id = :industryId
          AND j.jobType = :jobType
          AND j.id <> :jobId
        ORDER BY function('RAND')
        """)
    List<Job> findRandomRelatedJobsByJob(
            @Param("industryId") UUID industryId,
            @Param("jobType") JobType jobType,
            @Param("jobId") UUID jobId,
            Pageable pageable
    );

    @Query("""
        select j from Job j
        where j.industry.id in :industryIds
        order by function('RAND')
""")
    List<Job> findRandomRelatedJobsByJobs(
            @Param("industryIds") List<UUID> industryIds, Pageable pageable
    );

    Page<Job> findByRecruiter_UserIdAndStatus(UUID recruiterId, JobStatus status, Pageable pageable);

    @Query(
            value = "SELECT * FROM jobs j WHERE j.id IN :ids ORDER BY FIELD(j.id, :ids)",
            nativeQuery = true
    )
    List<Job> findAllInOrder(@Param("ids") List<UUID> ids);

    List<Job> findAllByStatus(JobStatus status);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' AND j.applicationDeadline < :today")
    List<Job> findExpiredJobs(@Param("today") LocalDate today);
}



