package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.RecommendedJob;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;

import java.util.List;
import java.util.UUID;

public interface JobRecommendationStrategy {
    List<JobResponse> recommend(int limit);
    double calculateScore(JobSeeker jobSeeker, Job job);
}
