package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.JobDocument;

import java.time.LocalDate;
import java.util.UUID;

public interface JobService {
    PageResponse<JobDocument> searchJobs(
            int page,
            int size,
            String keyword,
            Double salaryMin,
            Double salaryMax,
            String location,
            String experience,
            String jobType,
            String industry,
            LocalDate postedFrom,
            LocalDate postedTo,
            LocalDate deadlineFrom,
            LocalDate deadlineTo
    );

    PageResponse<JobResponse> getAllJobs(int page, int size);

    PageResponse<JobResponse> getJobsByIndustry(UUID industryId, int page, int size);

    JobResponse getJobById(UUID id);

    JobResponse createJob(JobRequest request);

    JobResponse updateJob(UUID id, JobRequest request);

    void deleteJob(UUID id);
}
