package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.enums.DashboardScope;
import com.hcmut.bkjob.enums.DashboardTimeType;

import java.util.List;

public interface DashboardService {
    DashboardStatsResponse getDashboardStats(int days);
    DashboardStatisticResponse getGeneralStatistics(DashboardTimeType timeType);
    List<DashboardIndustry> getDashboardIndustry(DashboardTimeType timeType);
    DashboardApplicationResponse getGeneralDashboardApplication(DashboardTimeType timeType);
    List<DashboardJob> getGeneralDashboardJob(DashboardTimeType timeType);
    List<DashboardCompany> getDashboardCompany(DashboardTimeType timeType, int page, int size);
    DashboardStatisticResponse getCompanyStatistics(DashboardTimeType timeType);
    DashboardApplicationResponse getCompanyDashboardApplication(DashboardTimeType timeType);
    List<DashboardJob> getCompanyDashboardJob(DashboardTimeType timeType);
}
