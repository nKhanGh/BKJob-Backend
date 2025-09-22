package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobMapper {
    private final IndustryMapper industryMapper;
    private final UserMapper userMapper;
    private final ApplicationRepository applicationRepository;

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
                .yearExperienceRequired(job.getYearExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .skillRequired(job.getSkillRequired())
                .status(job.getStatus())
                .applicationDeadline(job.getApplicationDeadline())
//                .viewCount(job.getViewCount())
                .applicationCount(applicationRepository.countAllByJobId(job.getId()))
                .recruiter(userMapper.toResponse(job.getRecruiter().getUser()))
                .industry(industryMapper.toResponse(job.getIndustry()))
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
                .yearExperienceRequired(request.getYearExperienceRequired())
                .educationRequired(request.getEducationRequired())
                .skillRequired(request.getSkillRequired())
                .status(request.getStatus())
                .applicationDeadline(request.getApplicationDeadline())
//                .viewCount(0)
//                .applicationCount(0)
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
        job.setYearExperienceRequired(request.getYearExperienceRequired());
        job.setEducationRequired(request.getEducationRequired());
        job.setSkillRequired(request.getSkillRequired());
        job.setStatus(request.getStatus());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setRecruiter(recruiter);
        job.setIndustry(industry);
    }

    public JobDocument toDocument(Job job) {
        return JobDocument.builder()
                .id(job.getId())
                .title(job.getTitle())
                .companyName(job.getRecruiter().getName())
                .build();
    }
}