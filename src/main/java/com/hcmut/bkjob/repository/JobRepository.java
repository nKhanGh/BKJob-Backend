package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    Page<Job> findByIndustryId(UUID industryId, Pageable pageable);
    List<Job> findByStatusAndApplicationDeadlineAfter(JobStatus status, LocalDate deadline);

    @Query("""
            SELECT j FROM Job j
            WHERE (:ids IS NULL OR j.id IN :ids)
              AND (:salaryMin IS NULL OR j.salaryMin >= :salaryMin)
              AND (:salaryMax IS NULL OR j.salaryMax <= :salaryMax)
              AND (:location IS NULL OR j.workLocation = :location)
              AND (:experience IS NULL OR j.experienceRequired = :experience)
              AND (:jobType IS NULL OR j.jobType = :jobType)
        """)
    Page<Job> searchWithFilters(
            @Param("ids") List<UUID> ids,
            @Param("salaryMin") Double salaryMin,
            @Param("salaryMax") Double salaryMax,
            @Param("location") String location,
            @Param("experience") String experience,
            @Param("jobType") String jobType,
            Pageable pageable
    );
}