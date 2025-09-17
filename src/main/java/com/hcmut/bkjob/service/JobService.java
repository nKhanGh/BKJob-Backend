package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;

import java.util.List;
import java.util.UUID;

public interface JobService {
    List<JobResponse> getAllJobs();

    JobResponse getJobById(UUID id);

    JobResponse createJob(JobRequest request);

    JobResponse updateJob(UUID id, JobRequest request);

    void deleteJob(UUID id);
}
