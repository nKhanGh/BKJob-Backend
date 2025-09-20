package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface JobSeekerService {
    UserResponse create(JobSeekerRequest request);
    UserResponse update(UUID userId, JobSeekerUpdateRequest request, MultipartFile cv, MultipartFile avatar) throws IOException;
}