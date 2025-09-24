package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.JobSearchRequest;

import java.util.UUID;

public interface JobSearchService {
    void logSearch(UUID userId, JobSearchRequest searchRequest);
}
