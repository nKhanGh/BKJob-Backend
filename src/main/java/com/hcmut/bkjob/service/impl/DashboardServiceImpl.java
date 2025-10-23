package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.DashboardService;
import com.hcmut.bkjob.service.JobViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;
    private final JobViewService jobViewService;
    private final UserMapper userMapper;

    @Override
    public DashboardStatsResponse getDashboardStats(int days) {
        long totalJobs = jobRepository.count();
        long totalUsers = userRepository.count();
        long totalCompanies = recruiterRepository.count();
        long totalApplications = applicationRepository.count();

        List<JobResponse> topViewedJobs = jobViewService.getTopViewedJobs(days, 5);
        List<JobResponse> topAppliedJobs = applicationService.getTopAppliedJobs(days, 5);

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

    private double calculatePercentChange(long current, long previous){
        if (previous == 0) return 0;
        return ((double)(current - previous) / previous * 100);
    }
    private double calculateRatio(long par, long sum){
        if (sum == 0) return 0;
        return ((double) par / sum * 100);
    }

    @Override
    public DashboardStatisticResponse getStatistics(DashboardTimeType timeType) {
        LocalDate date1;
        Instant date2;
        if (timeType == DashboardTimeType.MONTH) {
            date1 = LocalDate.now().minusMonths(1);
            date2 = Instant.now().minus(30, ChronoUnit.DAYS);
        } else if (timeType == DashboardTimeType.WEEK){
            date1 = LocalDate.now().minusWeeks(1);
            date2 = Instant.now().minus(7, ChronoUnit.DAYS);
        } else throw new AppException(ErrorCode.DASHBOARD_TIME_TYPE_NOT_VALID);
        long totalJobs = jobRepository.countByStatusAndApplicationDeadlineAfter(JobStatus.ACTIVE, LocalDate.now());
        long preTotalJobs = jobRepository.countByStatusAndApplicationDeadlineAfter(JobStatus.ACTIVE, date1);
        double jobRatio = calculatePercentChange(totalJobs, preTotalJobs);

        long totalUsers = userRepository.countByTypeAndCreatedAtBeforeAndStatus(UserType.JOB_SEEKER, Instant.now(), UserStatus.ACTIVE);
        long preTotalUsers = userRepository.countByTypeAndCreatedAtBeforeAndStatus(UserType.JOB_SEEKER, date2, UserStatus.ACTIVE);
        double  userRatio = calculatePercentChange(totalUsers, preTotalUsers);

        long totalCompanies = userRepository.countByTypeAndCreatedAtBeforeAndStatus(UserType.RECRUITER, Instant.now(), UserStatus.ACTIVE);
        long preTotalCompany = userRepository.countByTypeAndCreatedAtBeforeAndStatus(UserType.RECRUITER,  date2, UserStatus.ACTIVE);
        double companyRatio = calculatePercentChange(totalCompanies, preTotalCompany);

        long totalApplications = applicationRepository.countByStatusAndCreatedAtBefore(ApplicationStatus.PENDING, Instant.now());
        long preTotalApplication = applicationRepository.countByStatusAndCreatedAtBefore(ApplicationStatus.PENDING, date2);
        double  applicationRatio = calculatePercentChange(totalApplications, preTotalApplication);

        return DashboardStatisticResponse.builder()
                .totalJobs(totalJobs)
                .jobRatio(jobRatio)
                .totalUsers(totalUsers)
                .userRatio(userRatio)
                .totalCompanies(totalCompanies)
                .companyRatio(companyRatio)
                .totalApplications(totalApplications)
                .applicationRatio(applicationRatio)
                .build();
    }

    @Override
    public List<DashboardIndustry> getDashboardIndustry(DashboardTimeType timeType) {
        Instant date;
        if (timeType == DashboardTimeType.MONTH)
            date = Instant.now().minus(30, ChronoUnit.DAYS);
        else if (timeType == DashboardTimeType.WEEK){
            date = Instant.now().minus(7, ChronoUnit.DAYS);
        } else throw new AppException(ErrorCode.DASHBOARD_TIME_TYPE_NOT_VALID);
        List<Object[]> industries =  applicationRepository.getTopAppliedIndustries(date, Pageable.ofSize(6));
        long currentCount = industries.stream().mapToLong(a -> ((long) a[1])).sum();
        long count = applicationRepository.countByCreatedAtAfter(date);
        List<DashboardIndustry> response = new java.util.ArrayList<>(industries.stream().map(a ->
                DashboardIndustry.builder().industryName((String) a[0]).numApply((long) a[1]).build()
        ).toList());
        response.add(DashboardIndustry.builder().industryName("Other").numApply(count - currentCount).build());
        return response;
    }

    @Override
    public DashboardApplicationResponse getDashboardApplication(DashboardTimeType timeType) {
        Instant date;
        if (timeType == DashboardTimeType.MONTH) date = Instant.now().minus(30, ChronoUnit.DAYS);
        else if (timeType == DashboardTimeType.WEEK) date = Instant.now().minus(7, ChronoUnit.DAYS);
        else throw new AppException(ErrorCode.DASHBOARD_TIME_TYPE_NOT_VALID);
        long acceptTotal = applicationRepository.countByUpdatedAtAfterAndStatus(date, ApplicationStatus.ACCEPTED);
        long rejectedTotal = applicationRepository.countByUpdatedAtAfterAndStatus(date, ApplicationStatus.REJECTED);
        long pendingTotal = applicationRepository.countByUpdatedAtAfterAndStatus(date, ApplicationStatus.PENDING);
        long sum =  acceptTotal + rejectedTotal + pendingTotal;

        double acceptPercent = calculateRatio(acceptTotal, sum);
        double rejectedPercent = calculateRatio(rejectedTotal, sum);
        double pendingPercent = calculateRatio(pendingTotal, sum);
        return DashboardApplicationResponse.builder()
                .acceptPercent(acceptPercent)
                .acceptTotal(acceptTotal)
                .pendingTotal(pendingTotal)
                .pendingPercent(pendingPercent)
                .rejectTotal(rejectedTotal)
                .rejectPercent(rejectedPercent)
                .build();
    }

    @Override
    public List<DashboardJob> getDashboardJob(DashboardTimeType timeType) {
        Instant endDate = Instant.now();
        int defaultStep = timeType == DashboardTimeType.MONTH ? 30 : 7;
        List<DashboardJob> response = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            ZonedDateTime zdt = endDate.atZone(ZoneId.systemDefault());
            int step = defaultStep;

            if (i == 0 && timeType == DashboardTimeType.MONTH && zdt.getDayOfMonth() != 1) {
                step = zdt.getDayOfMonth();
            }

            Instant startDate = endDate.minus(step, ChronoUnit.DAYS);
            long count = jobRepository.countByCreatedAtBetween(startDate, endDate);

            String label = timeType == DashboardTimeType.MONTH
                    ? endDate.atZone(ZoneId.systemDefault()).getMonth().toString()
                    : startDate.atZone(ZoneId.systemDefault()).getDayOfMonth() + "/"
                    + startDate.atZone(ZoneId.systemDefault()).getMonth().toString()
                    + " - " + endDate.atZone(ZoneId.systemDefault()).getDayOfMonth()
                    + "/" + endDate.atZone(ZoneId.systemDefault()).getMonth().toString();

            response.add(DashboardJob.builder()
                    .name(label)
                    .count(count)
                    .build());

            endDate = startDate;
        }

        return response;
    }

    @Override
    public List<DashboardCompany> getDashboardCompany(DashboardTimeType timeType, int page, int size) {
        Instant betweenDate;
        Instant firstDate;
        if(timeType == DashboardTimeType.WEEK) {
            betweenDate = Instant.now().minus(7, ChronoUnit.DAYS);
            firstDate = Instant.now().minus(14, ChronoUnit.DAYS);
        }
        else if (timeType == DashboardTimeType.MONTH){
            betweenDate = Instant.now().minus(30, ChronoUnit.DAYS);
            firstDate = Instant.now().minus(60, ChronoUnit.DAYS);
        }

        else throw new AppException(ErrorCode.DASHBOARD_TIME_TYPE_NOT_VALID);
        Pageable pageable = PageRequest.of(page, size);
        List<Object[]> response = applicationRepository.getTopAppliedCompany(betweenDate, Instant.now(),  pageable);
        List<User> users = response.stream().map(r -> userRepository.findById((UUID) r[0])
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))).toList();
        List<DashboardCompany> res = new ArrayList<>();
        for(int i = 0; i < users.size(); i++){
            User user = users.get(i);
            DashboardCompany companyResponse = DashboardCompany.builder()
                    .district(user.getRecruiter().getAddress().getDistrict())
                    .province(user.getRecruiter().getAddress().getProvince())
                    .applyCount((long) response.get(i)[1])
                    .avatarUrl(user.getAvatarUrl())
                    .companyName(user.getRecruiter().getCompanyName())
                    .userId(user.getId())
                    .applyRatio(
                            calculatePercentChange(
                                    (long) response.get(i)[1],
                                    applicationRepository.countByIdAndCreatedAtBetween(user.getId(), firstDate, betweenDate)
                            )
                    )
                    .build();
            res.add(companyResponse);

        }

        return res;
    }
}