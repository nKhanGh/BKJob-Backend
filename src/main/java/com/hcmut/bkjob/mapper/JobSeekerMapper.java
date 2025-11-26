package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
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
                .yearExperience(jobSeeker.getYearExperience())
                .jobStatus(jobSeeker.getJobStatus())
                .skills(jobSeeker.getSkills())
                .languages(jobSeeker.getLanguages())
                .cv(jobSeeker.getCv())
                .build();
    }

    public void updateJobSeeker(JobSeekerUpdateRequest request, JobSeeker jobSeeker) {
        if (jobSeeker == null || request == null) return;
        if(request.getFullName() != null)
            jobSeeker.setFullName(request.getFullName());
        if(request.getGender() != null)
            jobSeeker.setGender(request.getGender());
        if(request.getBio() != null)
            jobSeeker.setBio(request.getBio());
        if(request.getDob() != null)
            jobSeeker.setDob(request.getDob());
        if(request.getExperience() != null)
            jobSeeker.setExperience(request.getExperience());
        jobSeeker.setYearExperience(request.getYearExperience());
        if(request.getJobStatus() != null)
            jobSeeker.setJobStatus(request.getJobStatus());
        if(request.getSkills() != null)
            jobSeeker.setSkills(request.getSkills());
        if(request.getLanguages() != null)
            jobSeeker.setLanguages(request.getLanguages());
    }
}