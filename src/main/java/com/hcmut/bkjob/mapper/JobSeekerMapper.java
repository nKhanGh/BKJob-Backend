package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.JobSeekerResponse;
import com.hcmut.bkjob.entity.JobSeeker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobSeekerMapper {

    public JobSeekerResponse toResponse(JobSeeker jobSeeker) {
        if (jobSeeker == null) return null;
        return JobSeekerResponse.builder()
                .userId(jobSeeker.getUserId())
                .fullName(jobSeeker.getFullName())
                .gender(jobSeeker.getGender())
                .bio(jobSeeker.getBio())
                .dob(jobSeeker.getDob())
                .experience(jobSeeker.getExperience())
                .jobStatus(jobSeeker.getJobStatus())
                .skill(jobSeeker.getSkill())
                .language(jobSeeker.getLanguage())
                .cv(jobSeeker.getCv())
                .build();
    }
}