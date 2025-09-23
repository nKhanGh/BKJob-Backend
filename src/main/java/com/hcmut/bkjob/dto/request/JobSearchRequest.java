package com.hcmut.bkjob.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobSearchRequest {
    private String keyword;
    private Double salaryMin;
    private Double salaryMax;
    private String jobType;
    private String workLocation;
    private String experienceRequired;
    private String industryName;
    private String district;
    private String province;
}