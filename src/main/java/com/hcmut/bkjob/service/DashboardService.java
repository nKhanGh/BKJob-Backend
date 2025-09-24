package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.DashboardStatsResponse;

public interface DashboardService {
    DashboardStatsResponse getDashboardStats(int days);
}
