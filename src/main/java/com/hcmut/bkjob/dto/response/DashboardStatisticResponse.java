package com.hcmut.bkjob.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatisticResponse {
    private long totalJobs;
    private double jobRatio;
    private long totalUsers;
    private double userRatio;
    private long totalCompanies;
    private double companyRatio;
    private long totalApplications;
    private double applicationRatio;

}
