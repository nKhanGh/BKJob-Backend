package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.nimbusds.jose.JOSEException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface JobSeekerService {
    UserCreationResponse create(JobSeekerRequest request) throws JOSEException;
    UserResponse update(UUID userId, JobSeekerUpdateRequest request, MultipartFile cv, MultipartFile avatar, boolean adminResetAvatar) throws IOException;

    PageResponse<UserResponse> getRecommendationJobSeekers(int page, int size);
}