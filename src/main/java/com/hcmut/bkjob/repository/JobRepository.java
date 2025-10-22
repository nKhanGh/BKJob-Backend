package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.enums.JobStatus;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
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




}