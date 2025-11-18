package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ReportFilterRequest;
import com.hcmut.bkjob.dto.request.ReportRequest;
import com.hcmut.bkjob.dto.response.ReportDashboardResponse;
import com.hcmut.bkjob.dto.response.ReportResponse;
import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;

import java.util.List;
import java.util.UUID;

public interface ReportService {
    ReportResponse getReport(UUID reportId);
    List<ReportResponse> getReports();
    ReportResponse createReport(ReportRequest request);
    ReportDashboardResponse  getReportsFiltered(ReportFilterRequest filter, int page, int size);
    ReportResponse setReportStatus(UUID reportId, ReportStatus status);
}
