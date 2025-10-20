package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;

import java.util.List;
import java.util.UUID;

public interface JobRecommendationStrategy {
    PageResponse<JobResponse> recommend(int page, int size);
    double calculateScore(JobSeeker jobSeeker, Job job);
}
