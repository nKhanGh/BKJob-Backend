package com.hcmut.bkjob.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequestForRecruiter;
import com.hcmut.bkjob.dto.response.JobResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface JobService {
    PageResponse<JobResponse> searchJobs(
            int page,
            int size,
            JobSearchRequest request,
            Instant postedAfter
    ) throws JsonProcessingException;

    PageResponse<JobResponse> searchJobsForRecruiter(
            int page, int size, JobSearchRequestForRecruiter request
    );

    PageResponse<JobResponse> getAllJobs(int page, int size);

    PageResponse<JobResponse> getJobsByIndustry(UUID industryId, int page, int size);

    JobResponse getJobById(UUID id);

    JobResponse createJob(JobRequest request);
    List<JobResponse> createJobs(List<JobRequest> requests);

    JobResponse updateJob(UUID id, JobRequest request) throws JsonProcessingException;

    void deleteJob(UUID id);
    void inactiveJob(UUID id, String reason);
    void migrateAllJobsToElastic();

    List<JobResponse> getRelativeJobByUserApplication(UUID userId);
    List<JobResponse> getRelativeJobByJob(UUID jobId);
    List<JobResponse> getRelativeJobBySavedJobs(UUID userId);

    List<JobResponse> getActiveJobByRecruiter(UUID recruiterId);
}
