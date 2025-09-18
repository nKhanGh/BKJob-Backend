package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.SavedJobResponse;
import com.hcmut.bkjob.entity.SavedJob;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SavedJobMapper {
    private final UserMapper userMapper;
    private final JobMapper jobMapper;

    public SavedJobResponse toResponse(SavedJob savedJob) {
        if (savedJob == null) return null;
        return SavedJobResponse.builder()
                .id(savedJob.getId())
                .jobSeeker(userMapper.toResponse(savedJob.getJobSeeker().getUser()))
                .job(jobMapper.toResponse(savedJob.getJob()))
                .build();
    }
}