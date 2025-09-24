package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.dto.response.JobViewChartResponse;

import java.util.List;
import java.util.UUID;

public interface JobViewService {
    void logView(UUID userId, UUID jobId);
    List<JobResponse> getTopViewedJobs(int days, int limit);
    List<JobViewChartResponse> countViewsByDate(int days);
}
