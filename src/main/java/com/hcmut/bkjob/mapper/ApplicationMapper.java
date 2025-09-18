package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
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
                .cv(application.getCv())
                .jobSeeker(userMapper.toResponse(application.getJobSeeker().getUser()))
                .job(jobMapper.toResponse(application.getJob()))
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}