package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.dto.response.JobViewChartResponse;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobView;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobViewRepository;
import com.hcmut.bkjob.service.JobViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobViewServiceImpl implements JobViewService {

    private final JobViewRepository jobViewRepository;
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    @Override
    public void logView(UUID userId, UUID jobId) {
        JobView jobView = JobView.builder()
                .userId(userId)
                .jobId(jobId)
                .build();
        jobViewRepository.save(jobView);
    }

    public List<JobResponse> getTopViewedJobs(int days, int limit) {
        Instant fromDate = Instant.now().minus(days, ChronoUnit.DAYS);
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> result = jobViewRepository.findTopViewedJobs(fromDate, pageable);
        List<UUID> jobIds = result.stream()
                .map(row -> (UUID) row[0])
                .toList();

        List<Job> jobs = jobRepository.findAllById(jobIds);
        return jobs.stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Override
    public List<JobViewChartResponse> countViewsByDate(int days) {
        Instant fromDate = Instant.now().minus(days, ChronoUnit.DAYS);
        List<Object[]> result = jobViewRepository.countViewsByDate(fromDate);

        return result.stream()
                .map(row -> JobViewChartResponse.builder()
                        .date(((java.sql.Date) row[0]).toLocalDate())
                        .viewCount((Long) row[1])
                        .build()
                )
                .toList();
    }
}