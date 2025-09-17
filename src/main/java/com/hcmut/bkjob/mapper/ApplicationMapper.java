package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.ApplicationRequest;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus())
                .salaryExpect(application.getSalaryExpect())
                .jobSeekerId(application.getJobSeeker() != null ? application.getJobSeeker().getUser().getId() : null)
                .jobSeekerName(application.getJobSeeker() != null ? application.getJobSeeker().getFullName() : null)
                .jobId(application.getJob() != null ? application.getJob().getId() : null)
                .jobTitle(application.getJob() != null ? application.getJob().getTitle() : null)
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