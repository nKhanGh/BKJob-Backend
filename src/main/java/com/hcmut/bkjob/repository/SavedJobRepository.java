package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.SavedJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, UUID> {

    List<SavedJob> findByJobSeeker_User_Id(UUID userId);
    Optional<SavedJob> findByJobSeekerAndJob(JobSeeker jobSeeker, Job job);
    Page<SavedJob> findByJobSeeker_User_Id(UUID userId, Pageable pageable);
    boolean existsByJobSeeker_User_IdAndJob_Id(UUID userId, UUID jobId);
}