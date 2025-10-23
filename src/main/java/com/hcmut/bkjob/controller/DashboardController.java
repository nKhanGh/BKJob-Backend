package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.enums.DashboardTimeType;
import com.hcmut.bkjob.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    @GetMapping("/statistics")
    public ApiResponse<DashboardStatisticResponse> getStatistics(
            @RequestParam DashboardTimeType timeType
            ){
        return ApiResponse.<DashboardStatisticResponse>builder()
                .result(dashboardService.getStatistics(timeType))
                .message("Dashboard statistics")
                .build();
    }

    @GetMapping("/industries")
    public ApiResponse<List<DashboardIndustry>> getIndustries(
            @RequestParam DashboardTimeType timeType
    ) {
        return ApiResponse.<List<DashboardIndustry>>builder()
                .result(dashboardService.getDashboardIndustry(timeType))
                .message("Dashboard industries")
                .build();
    }

    @GetMapping("/applications")
    public ApiResponse<DashboardApplicationResponse> getApplications(
            @RequestParam DashboardTimeType timeType
    ) {
        return ApiResponse.<DashboardApplicationResponse>builder()
                .result(dashboardService.getDashboardApplication(timeType))
                .message("Dashboard applications")
                .build();
    }

    @GetMapping("/jobs")
    public ApiResponse<List<DashboardJob>> getJobs(
            @RequestParam DashboardTimeType timeType
    ) {
        return ApiResponse.<List<DashboardJob>>builder()
                .result(dashboardService.getDashboardJob(timeType))
                .message("Dashboard jobs")
                .build();
    }

    @GetMapping("/companies")
    public ApiResponse<List<DashboardCompany>> getCompanies(
            @RequestParam DashboardTimeType timeType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ){
        return ApiResponse.<List<DashboardCompany>>builder()
                .result(dashboardService.getDashboardCompany(timeType, page, size))
                .message("Dashboard companies")
                .build();
    }
}