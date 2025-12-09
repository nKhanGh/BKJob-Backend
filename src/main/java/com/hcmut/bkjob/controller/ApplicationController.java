package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ApplicationFilterRequest;
import com.hcmut.bkjob.dto.request.ApplicationRecruiterFilterRequest;
import com.hcmut.bkjob.dto.response.ApplicationDashboardResponse;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.enums.ApplicationStatus;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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
            @RequestPart(value = "cv") MultipartFile cvFile
    ) throws IOException {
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
    public ApiResponse<PageResponse<ApplicationResponse>> getAllByJob(
            @PathVariable UUID jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getAllByJob(jobId, page, size))
                .build();
    }

    @GetMapping("/job-seeker")
    public ApiResponse<PageResponse<ApplicationResponse>> getApplicationsByJobSeeker(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID jobSeekerId = userService.getMyInfo().getId();
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getAllByJobSeeker(jobSeekerId, page, size))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<ApplicationResponse>> getAllByJob(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getAll(page, size))
                .build();

    }


    @GetMapping("/recruiter/{recruiterId}")
    public ApiResponse<PageResponse<ApplicationResponse>> getAllByRecruiterId(
            @PathVariable UUID recruiterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getAllByRecruiter(recruiterId, page, size))
                .build();
    }

    @GetMapping("/recruiter")
    public ApiResponse<PageResponse<ApplicationResponse>> getAllByRecruiter(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        UUID recruiterId = userService.getMyInfo().getId();
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getAllByRecruiter(recruiterId, page, size))
                .build();
    }

    @GetMapping("/filter")
    public ApiResponse<PageResponse<ApplicationResponse>> getFilter(
            ApplicationFilterRequest request,
            @RequestParam int page,
            @RequestParam int size
    ){
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getFilterApplications(request, page, size))
                .build();
    }

    @GetMapping("/filter/recruiter")
    public ApiResponse<PageResponse<ApplicationResponse>> getFilterRecruiter(
            ApplicationRecruiterFilterRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<ApplicationResponse>>builder()
                .result(applicationService.getFilterApplicationsForRecruiter(request, page, size))
                .build();
    }

    @GetMapping("/dashboard")
    public ApiResponse<ApplicationDashboardResponse> getDashboard() {
        return ApiResponse.<ApplicationDashboardResponse>builder()
                .result(applicationService.getApplicationDashboard())
                .build();
    }
}