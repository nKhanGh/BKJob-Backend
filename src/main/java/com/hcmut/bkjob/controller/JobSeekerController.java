package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.service.JobSeekerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/job-seekers")
@RequiredArgsConstructor
public class JobSeekerController {

    private final JobSeekerService jobSeekerService;

    @PostMapping
    public ApiResponse<UserResponse> create(@RequestBody JobSeekerRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(jobSeekerService.create(request))
                .build();
    }
}