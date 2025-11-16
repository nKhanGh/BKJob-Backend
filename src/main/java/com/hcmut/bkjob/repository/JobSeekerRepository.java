package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.JobSeeker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobSeekerRepository extends JpaRepository<JobSeeker, UUID> {
    List<JobSeeker> findAllByFullNameContainingIgnoreCase(String fullName);
}
