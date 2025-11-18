package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ReportFilterRequest;
import com.hcmut.bkjob.dto.request.ReportRequest;
import com.hcmut.bkjob.dto.response.ReportDashboardResponse;
import com.hcmut.bkjob.dto.response.ReportResponse;
import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.service.ReportService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/reports")
@Slf4j
public class ReportController {
    ReportService reportService;

    @GetMapping("/{reportId}")
    public ApiResponse<ReportResponse> getReport(@PathVariable  UUID reportId) {
        return ApiResponse.<ReportResponse>builder()
                .result(reportService.getReport(reportId))
                .build();
    }

    @GetMapping
    public ApiResponse<List<ReportResponse>> getReports() {
        return ApiResponse.<List<ReportResponse>>builder()
                .result(reportService.getReports())
                .build();
    }

    @PostMapping
    public ApiResponse<ReportResponse> createReport(@RequestBody ReportRequest request) {
        return  ApiResponse.<ReportResponse>builder()
                .result(reportService.createReport(request))
                .build();
    }

    @GetMapping("/filter")
    public ApiResponse<ReportDashboardResponse> getFilteredReports(
            ReportFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("getFilteredReports: page={}, size={}", page, size);
        return ApiResponse.<ReportDashboardResponse >builder()
                .result(reportService.getReportsFiltered(filter, page, size))
                .build();
    }

    @PostMapping("/set-status/{reportId}/{status}")
    public ApiResponse<ReportResponse> setReportStatus(@PathVariable UUID reportId, @PathVariable ReportStatus status) {
        return ApiResponse.<ReportResponse>builder()
                .result(reportService.setReportStatus(reportId, status))
                .build();
    }

}
