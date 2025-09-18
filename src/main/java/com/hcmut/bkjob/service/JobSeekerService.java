package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.response.UserResponse;

public interface JobSeekerService {
    UserResponse create(JobSeekerRequest request);
}