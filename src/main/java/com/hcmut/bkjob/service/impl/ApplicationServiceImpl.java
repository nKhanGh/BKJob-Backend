package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.ApplicationRequest;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.mapper.ApplicationMapper;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final JobRepository jobRepository;
    private final ApplicationMapper applicationMapper;

    @Override
    public ApplicationResponse create(ApplicationRequest request) {
        JobSeeker jobSeeker = jobSeekerRepository.findById(request.getJobSeekerId())
                .orElseThrow(() -> new RuntimeException("Job seeker not found"));
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new RuntimeException("Job not found"));

        Application application = applicationMapper.toEntity(request, jobSeeker, job);
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    public ApplicationResponse update(UUID id, ApplicationRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        JobSeeker jobSeeker = jobSeekerRepository.findById(request.getJobSeekerId())
                .orElseThrow(() -> new RuntimeException("Job seeker not found"));
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new RuntimeException("Job not found"));
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus(request.getStatus());
        application.setSalaryExpect(request.getSalaryExpect());
        application.setJobSeeker(jobSeeker);
        application.setJob(job);

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    public void delete(UUID id) {
        applicationRepository.deleteById(id);
    }

    @Override
    public ApplicationResponse getById(UUID id) {
        return applicationRepository.findById(id)
                .map(applicationMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    @Override
    public List<ApplicationResponse> getAll() {
        return applicationRepository.findAll()
                .stream()
                .map(applicationMapper::toResponse)
                .collect(Collectors.toList());
    }
}