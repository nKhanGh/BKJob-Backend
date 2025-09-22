package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;

import java.util.List;
import java.util.UUID;

public interface JobService {
    PageResponse<JobResponse> searchJobs(
            int page,
            int size,
            String keyword
    );

    PageResponse<JobResponse> getAllJobs(int page, int size);

    PageResponse<JobResponse> getJobsByIndustry(UUID industryId, int page, int size);

    JobResponse getJobById(UUID id);

    JobResponse createJob(JobRequest request);
    List<JobResponse> createJobs(List<JobRequest> requests);

    JobResponse updateJob(UUID id, JobRequest request);

    void deleteJob(UUID id);

    void migrateAllJobsToElastic();
}
