package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.nimbusds.jose.JOSEException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface RecruiterService {
    UserCreationResponse create(RecruiterRequest request) throws JOSEException;
    UserResponse update(UUID userId, RecruiterUpdateRequest request, MultipartFile avatar, boolean adminResetAvatar) throws IOException;
    PageResponse<UserResponse> rankingCompanyByApplication(int page, int size);
}