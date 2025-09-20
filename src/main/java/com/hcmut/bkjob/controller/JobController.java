package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/search")
    public ApiResponse<PageResponse<JobDocument>> searchJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double salaryMin,
            @RequestParam(required = false) Double salaryMax,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate postedFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate postedTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineTo
    ) {
        return ApiResponse.<PageResponse<JobDocument>>builder()
                .result(jobService.searchJobs(
                        page, size, keyword,
                        salaryMin, salaryMax,
                        location, experience, jobType,
                        industry, postedFrom, postedTo,
                        deadlineFrom, deadlineTo
                ))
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
            @RequestBody JobRequest request) {
        return ApiResponse.<JobResponse>builder()
                .result(jobService.updateJob(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public void deleteJob(@PathVariable UUID id) {
        jobService.deleteJob(id);
    }
}