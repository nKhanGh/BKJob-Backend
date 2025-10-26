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
    private long schedJobs;
    private double jobRatio;
    private long totalUsers;
    private long schedUsers;
    private double userRatio;
    private long totalCompanies;
    private long schedCompanies;
    private double companyRatio;
    private long totalApplications;
    private long schedApplications;
    private double applicationRatio;

}
