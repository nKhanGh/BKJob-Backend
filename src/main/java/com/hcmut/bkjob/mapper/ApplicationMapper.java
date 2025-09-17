package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.ApplicationRequest;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplicationMapper {
    private final JobMapper jobMapper;
    private final UserMapper userMapper;

    public ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus())
                .salaryExpect(application.getSalaryExpect())
                .userResponse(userMapper.toResponse(application.getJobSeeker().getUser()))
                .jobResponse(jobMapper.toResponse(application.getJob()))
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }

    public Application toEntity(ApplicationRequest request, JobSeeker jobSeeker, Job job) {
        return Application.builder()
                .coverLetter(request.getCoverLetter())
                .status(request.getStatus())
                .salaryExpect(request.getSalaryExpect())
                .jobSeeker(jobSeeker)
                .job(job)
                .build();
    }
}