package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.enums.DashboardTimeType;

import java.util.List;

public interface DashboardService {
    DashboardStatsResponse getDashboardStats(int days);
    DashboardStatisticResponse getStatistics(DashboardTimeType timeType);
    List<DashboardIndustry> getDashboardIndustry(DashboardTimeType timeType);
    DashboardApplicationResponse getDashboardApplication(DashboardTimeType timeType);
    List<DashboardJob> getDashboardJob(DashboardTimeType timeType);
    List<DashboardCompany> getDashboardCompany(DashboardTimeType timeType, int page, int size);
}
