package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.response.DashboardStatsResponse;
import com.hcmut.bkjob.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardStatsResponse> getDashboard(
            @RequestParam int days
    ) {
        return ApiResponse.<DashboardStatsResponse>builder()
                .result(dashboardService.getDashboardStats(days))
                .message("Dashboard stats")
                .build();
    }
}