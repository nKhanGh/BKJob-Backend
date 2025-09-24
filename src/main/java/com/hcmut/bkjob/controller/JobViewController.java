package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.service.JobViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/job-views")
@RequiredArgsConstructor
public class JobViewController {
    private final JobViewService jobViewService;

    @GetMapping("/top")
    public ApiResponse<List<JobResponse>> getTopViewedJobs(@RequestParam(defaultValue = "7") int days,
                                                           @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.<List<JobResponse>>builder()
                .result(jobViewService.getTopViewedJobs(days, limit))
                .message("get top viewed jobs")
                .build();
    }
}