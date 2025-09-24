package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.response.DashboardStatsResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.dto.response.JobViewChartResponse;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.DashboardService;
import com.hcmut.bkjob.service.JobViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;
    private final JobViewService jobViewService;

    @Override
    public DashboardStatsResponse getDashboardStats(int days) {
        long totalJobs = jobRepository.count();
        long totalUsers = userRepository.count();
        long totalCompanies = recruiterRepository.count();
        long totalApplications = applicationRepository.count();

        List<JobResponse> topViewedJobs = jobViewService.getTopViewedJobs(days, 5);
        List<JobResponse> topAppliedJobs = applicationService.getTopAppliedJobs(days, 5);

        // query jobViewsOverTime từ JobViewRepository, group by date
        List<JobViewChartResponse> jobViewsOverTime = jobViewService.countViewsByDate(days);

        return DashboardStatsResponse.builder()
                .totalJobs(totalJobs)
                .totalUsers(totalUsers)
                .totalCompanies(totalCompanies)
                .totalApplications(totalApplications)
                .topViewedJobs(topViewedJobs)
                .topAppliedJobs(topAppliedJobs)
                .jobViewsOverTime(jobViewsOverTime)
                .build();
    }
}