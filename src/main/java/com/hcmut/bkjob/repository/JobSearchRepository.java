package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.JobSearch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobSearchRepository extends JpaRepository<JobSearch, UUID> {
}