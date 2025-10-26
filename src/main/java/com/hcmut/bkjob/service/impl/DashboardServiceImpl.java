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
import com.hcmut.bkjob.service.UserService;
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
    private final UserService userService;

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
    public DashboardStatisticResponse getGeneralStatistics(DashboardTimeType timeType) {
        int step = (timeType == DashboardTimeType.WEEK) ? 7 : 30;
        Instant now = Instant.now();
        Instant currentStart = now.minus(step, ChronoUnit.DAYS);
        Instant previousStart = currentStart.minus(step, ChronoUnit.DAYS);

        // JOBS
        long totalJobs = jobRepository.count();
        long schedJobs = jobRepository.countByCreatedAtBetween(currentStart, now);
        long preJobs = jobRepository.countByCreatedAtBetween(previousStart, currentStart);
        double jobRatio = calculatePercentChange(schedJobs, preJobs);

        // USERS
        long totalUsers = userRepository.countByTypeAndStatus(UserType.JOB_SEEKER, UserStatus.ACTIVE);
        long schedUsers = userRepository.countByTypeAndCreatedAtBetweenAndStatus(
                UserType.JOB_SEEKER, currentStart, now, UserStatus.ACTIVE);
        long preUsers = userRepository.countByTypeAndCreatedAtBetweenAndStatus(
                UserType.JOB_SEEKER, previousStart, currentStart, UserStatus.ACTIVE);
        double userRatio = calculatePercentChange(schedUsers, preUsers);

        // COMPANIES
        long totalCompanies = userRepository.countByTypeAndStatus(UserType.RECRUITER, UserStatus.ACTIVE);
        long schedCompanies = userRepository.countByTypeAndCreatedAtBetweenAndStatus(
                UserType.RECRUITER, currentStart, now, UserStatus.ACTIVE);
        long preCompany = userRepository.countByTypeAndCreatedAtBetweenAndStatus(
                UserType.RECRUITER, previousStart, currentStart, UserStatus.ACTIVE);
        double companyRatio = calculatePercentChange(schedCompanies, preCompany);

        // APPLICATIONS
        long totalApplications = applicationRepository.count();
        long schedApplications = applicationRepository.countByCreatedAtBetween(currentStart, now);
        long preApplications = applicationRepository.countByCreatedAtBetween(previousStart, currentStart);
        double applicationRatio = calculatePercentChange(schedApplications, preApplications);

        return DashboardStatisticResponse.builder()
                .totalJobs(totalJobs)
                .jobRatio(jobRatio)
                .schedJobs(schedJobs)
                .schedApplications(schedApplications)
                .schedCompanies(schedCompanies)
                .schedUsers(schedUsers)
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
    public DashboardApplicationResponse getGeneralDashboardApplication(DashboardTimeType timeType) {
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
    public List<DashboardJob> getGeneralDashboardJob(DashboardTimeType timeType) {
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

    // ========== COMPANY SCOPE ==========

    @Override
    public DashboardStatisticResponse getCompanyStatistics(DashboardTimeType timeType) {
        UUID companyId = getCurrentCompanyId();
        int step = (timeType == DashboardTimeType.WEEK) ? 7 : 30;
        Instant now = Instant.now();
        Instant currentStart = now.minus(step, ChronoUnit.DAYS);
        Instant previousStart = currentStart.minus(step, ChronoUnit.DAYS);

        // JOBS
        long totalJobs = jobRepository.countByRecruiter_UserId(companyId);
        long schedJobs = jobRepository.countByRecruiter_UserIdAndCreatedAtBetween(companyId, currentStart, now);
        long preJobs = jobRepository.countByRecruiter_UserIdAndCreatedAtBetween(companyId, previousStart, currentStart);
        double jobRatio = calculatePercentChange(schedJobs, preJobs);

        // APPLICATIONS
        long totalApplications = applicationRepository.countByJob_Recruiter_UserId(companyId);
        long schedApplications = applicationRepository.countByJob_Recruiter_UserIdAndCreatedAtBetween(companyId, currentStart, now);
        long preApplications = applicationRepository.countByJob_Recruiter_UserIdAndCreatedAtBetween(companyId, previousStart, currentStart);
        double applicationRatio = calculatePercentChange(schedApplications, preApplications);

        return DashboardStatisticResponse.builder()
                .totalJobs(totalJobs)
                .jobRatio(jobRatio)
                .schedJobs(schedJobs)
                .schedApplications(schedApplications)
                .schedCompanies(0L)
                .schedUsers(0L)
                .totalUsers(0L)
                .userRatio(0.0)
                .totalCompanies(0L)
                .companyRatio(0.0)
                .totalApplications(totalApplications)
                .applicationRatio(applicationRatio)
                .build();
    }

    @Override
    public DashboardApplicationResponse getCompanyDashboardApplication(DashboardTimeType timeType) {
        UUID companyId = getCurrentCompanyId();
        Instant date;
        if (timeType == DashboardTimeType.MONTH) date = Instant.now().minus(30, ChronoUnit.DAYS);
        else if (timeType == DashboardTimeType.WEEK) date = Instant.now().minus(7, ChronoUnit.DAYS);
        else throw new AppException(ErrorCode.DASHBOARD_TIME_TYPE_NOT_VALID);

        long acceptTotal = applicationRepository.countByJob_Recruiter_UserIdAndUpdatedAtAfterAndStatus(
                companyId, date, ApplicationStatus.ACCEPTED);
        long rejectedTotal = applicationRepository.countByJob_Recruiter_UserIdAndUpdatedAtAfterAndStatus(
                companyId, date, ApplicationStatus.REJECTED);
        long pendingTotal = applicationRepository.countByJob_Recruiter_UserIdAndUpdatedAtAfterAndStatus(
                companyId, date, ApplicationStatus.PENDING);
        long sum = acceptTotal + rejectedTotal + pendingTotal;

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
    public List<DashboardJob> getCompanyDashboardJob(DashboardTimeType timeType) {
        UUID companyId = getCurrentCompanyId();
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
            long count = jobRepository.countByRecruiter_UserIdAndCreatedAtBetween(companyId, startDate, endDate);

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

    private UUID getCurrentCompanyId() {
       return userService.getMyInfo().getId();
    }
}