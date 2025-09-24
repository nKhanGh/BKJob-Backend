package com.hcmut.bkjob.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsResponse {
    private long totalJobs;
    private long totalUsers;
    private long totalCompanies;
    private long totalApplications;

    private List<JobResponse> topViewedJobs;   // Danh sách job được xem nhiều nhất
    private List<JobResponse> topAppliedJobs;  // Danh sách job có nhiều ứng tuyển nhất

    // Thống kê xem thời gian nào thì job sẽ được xem nhiều nhất (ví dụ thứ 7 hay cuối năm, ... ?)
    private List<JobViewChartResponse> jobViewsOverTime;
}

