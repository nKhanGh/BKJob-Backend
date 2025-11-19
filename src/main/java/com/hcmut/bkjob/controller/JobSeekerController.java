package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.service.JobSeekerService;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/job-seekers")
@RequiredArgsConstructor
@Slf4j
public class JobSeekerController {

    private final JobSeekerService jobSeekerService;

    @PostMapping
    public ApiResponse<UserCreationResponse> create(@RequestBody JobSeekerRequest request) throws JOSEException {
        return ApiResponse.<UserCreationResponse>builder()
                .result(jobSeekerService.create(request))
                .build();
    }

    @PutMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserResponse> updateUser(
            @PathVariable UUID userId,
            @RequestPart("data") @Valid JobSeekerUpdateRequest request,
            @RequestPart(value = "cv", required = false) MultipartFile cv,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar,
            @RequestPart(value = "adminResetAvatar", required = false) boolean adminResetAvatar
            ) throws IOException {
        return ApiResponse.<UserResponse>builder()
                .result(jobSeekerService.update(userId, request, cv, avatar,adminResetAvatar))
                .build();
    }

    @GetMapping("/recommendations")
    public ApiResponse<PageResponse<UserResponse>> getRecommendationJobSeekers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .result(jobSeekerService.getRecommendationJobSeekers(page, size))
                .build();
    }
}