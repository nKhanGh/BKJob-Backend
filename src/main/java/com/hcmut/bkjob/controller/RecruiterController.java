package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.service.RecruiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recruiters")
@RequiredArgsConstructor
public class RecruiterController {

    private final RecruiterService recruiterService;

    @PostMapping
    public ApiResponse<UserResponse> create(@RequestBody RecruiterRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(recruiterService.create(request))
                .build();
    }
}