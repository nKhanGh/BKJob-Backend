package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;

public interface RecruiterService {
    UserResponse create(RecruiterRequest request);
}