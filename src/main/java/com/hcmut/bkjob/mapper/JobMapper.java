package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.Recruiter;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {

    public JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .benefits(job.getBenefits())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .jobType(job.getJobType())
                .workLocation(job.getWorkLocation())
                .experienceRequired(job.getExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .skillRequired(job.getSkillRequired())
                .status(job.getStatus())
                .applicationDeadline(job.getApplicationDeadline())
                .viewCount(job.getViewCount())
                .applicationCount(job.getApplicationCount())
                .recruiterId(job.getRecruiter() != null ? job.getRecruiter().getUserId() : null)
                .recruiterName(job.getRecruiter() != null ? job.getRecruiter().getName() : null)
                .industryId(job.getIndustry() != null ? job.getIndustry().getId() : null)
                .industryName(job.getIndustry() != null ? job.getIndustry().getName() : null)
                .build();
    }

    public Job toEntity(JobRequest request, Recruiter recruiter, Industry industry) {
        return Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .benefits(request.getBenefits())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .jobType(request.getJobType())
                .workLocation(request.getWorkLocation())
                .experienceRequired(request.getExperienceRequired())
                .educationRequired(request.getEducationRequired())
                .skillRequired(request.getSkillRequired())
                .status(request.getStatus())
                .applicationDeadline(request.getApplicationDeadline())
                .viewCount(0)
                .applicationCount(0)
                .recruiter(recruiter)
                .industry(industry)
                .build();
    }

    public void updateEntity(Job job, JobRequest request, Recruiter recruiter, Industry industry) {
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setBenefits(request.getBenefits());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setJobType(request.getJobType());
        job.setWorkLocation(request.getWorkLocation());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setEducationRequired(request.getEducationRequired());
        job.setSkillRequired(request.getSkillRequired());
        job.setStatus(request.getStatus());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setRecruiter(recruiter);
        job.setIndustry(industry);
    }
}