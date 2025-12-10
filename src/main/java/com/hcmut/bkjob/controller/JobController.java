package com.hcmut.bkjob.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.InactivateRequest;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequestForRecruiter;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.service.JobRecommendationStrategy;
import com.hcmut.bkjob.service.JobService;
import com.hcmut.bkjob.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final JobRecommendationStrategy jobRecommendationStrategy;
    private final UserService userService;

    @GetMapping("/search-by-keywords")
    public ApiResponse<PageResponse<JobResponse>> searchJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @ModelAttribute JobSearchRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant postedAfter
    ) throws JsonProcessingException {
        return ApiResponse.<PageResponse<JobResponse>>builder()
                .result(jobService.searchJobs(page, size, request, postedAfter))
                .build();
    }

    @GetMapping("/search/recruiter")
    public ApiResponse<PageResponse<JobResponse>> searchJobByRecruiter(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            JobSearchRequestForRecruiter request
            ){
        return ApiResponse.<PageResponse<JobResponse>>builder()
                .result(jobService.searchJobsForRecruiter(page, size, request))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<JobResponse>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<JobResponse>>builder()
                .result(jobService.getAllJobs(page, size))
                .build();
    }

    @GetMapping("/industries/{industryId}")
    public ApiResponse<PageResponse<JobResponse>> getJobByIndustry(
            @PathVariable UUID industryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<JobResponse>>builder()
                .result(jobService.getJobsByIndustry(industryId, page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<JobResponse> getJobById(@PathVariable UUID id) {
        return ApiResponse.<JobResponse>builder()
                .result(jobService.getJobById(id))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('RECRUITER')")
    public ApiResponse<JobResponse> createJob(@RequestBody JobRequest request) {
        return ApiResponse.<JobResponse>builder()
                .result(jobService.createJob(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<JobResponse> updateJob(
            @PathVariable UUID id,
            @RequestBody JobRequest request) throws JsonProcessingException {
        return ApiResponse.<JobResponse>builder()
                .result(jobService.updateJob(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public void deleteJob(@PathVariable UUID id) {
        jobService.deleteJob(id);
    }

    @PostMapping("/create-list")
    public ApiResponse<List<JobResponse>> createListJob(@RequestBody List<JobRequest> requests) {
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobService.createJobs(requests))
                .build();
    }

    @GetMapping("/recommendation")
    ApiResponse<PageResponse<JobResponse>> recommendationJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ApiResponse.<PageResponse<JobResponse>>builder()
                .result(jobRecommendationStrategy.recommend(page, size))
                .build();
    }

    @PostMapping("/migrate-all-jobs-to-elastic")
    public void migrateAllJobsToElastic() {
        jobService.migrateAllJobsToElastic();
    }

    @PostMapping("/inactive/{jobId}")
    public ApiResponse<Void> inactiveJob(@PathVariable UUID jobId, @RequestBody InactivateRequest request) {
        jobService.inactiveJob(jobId, request.getReason());
        return ApiResponse.<Void>builder()
                .message("Inactivate job successfully")
                .build();
    }

    @GetMapping("/relative/applications/{userId}")
    public ApiResponse<List<JobResponse>> getRelativeByUserApplication(@PathVariable UUID userId) {
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobService.getRelativeJobByUserApplication(userId))
                .build();
    }

    @GetMapping("/relative/job/{jobId}")
    public ApiResponse<List<JobResponse>> getRelativeJobsByJob(@PathVariable UUID jobId) {
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobService.getRelativeJobByJob(jobId))
                .build();
    }

    @GetMapping("/relative/saved-jobs")
    public ApiResponse<List<JobResponse>> getRelativeJobsByUserId() {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobService.getRelativeJobBySavedJobs(userId))
                .build();
    }

    @GetMapping("/recruiter/{recruiterId}")
    public ApiResponse<List<JobResponse>> getActiveJobByRecruiter(@PathVariable UUID recruiterId) {
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobService.getActiveJobByRecruiter(recruiterId))
                .build();
    }
}