package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.enums.ApplicationStatus;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;
    private final UserService userService;

    @PostMapping("/jobs/{jobId}")
    public ApiResponse<ApplicationResponse> applyJob(
            @PathVariable UUID jobId,
            @RequestParam("coverLetter") String coverLetter,
            @RequestPart("cv") MultipartFile cvFile
    ) {
        // Lấy jobSeekerId từ service
        UUID jobSeekerId = userService.getMyInfo().getId();

        return ApiResponse.<ApplicationResponse>builder()
                .result(applicationService.applyJob(jobId, jobSeekerId, coverLetter, cvFile))
                .message("Application submitted successfully!")
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<ApplicationResponse> updateApplicationStatus(
            @PathVariable UUID id,
            @RequestParam ApplicationStatus status
    ) {
        return ApiResponse.<ApplicationResponse>builder()
                .result(applicationService.updateApplicationStatus(id, status))
                .build();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        applicationService.delete(id);
    }

    @GetMapping("/{id}")
    public ApiResponse<ApplicationResponse> getById(@PathVariable UUID id) {
        return ApiResponse.<ApplicationResponse>builder()
                .result(applicationService.getById(id))
                .build();
    }

    @GetMapping("/jobs/{jobId}")
    public ApiResponse<List<ApplicationResponse>> getAllByJob(@PathVariable UUID jobId) {
        return ApiResponse.<List<ApplicationResponse>>builder()
                .result(applicationService.getAllByJob(jobId))
                .build();
    }

    @GetMapping("/job-seeker")
    public ApiResponse<List<ApplicationResponse>> getApplicationsByJobSeeker() {
        UUID jobSeekerId = userService.getMyInfo().getId();
        return ApiResponse.<List<ApplicationResponse>>builder()
                .result(applicationService.getAllByJobSeeker(jobSeekerId))
                .build();
    }
}