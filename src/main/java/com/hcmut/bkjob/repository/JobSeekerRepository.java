package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.JobSeeker;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobSeekerRepository extends CrudRepository<JobSeeker, UUID> {
}
