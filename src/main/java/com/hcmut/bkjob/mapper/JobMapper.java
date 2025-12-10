package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.*;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobViewRepository;
import com.hcmut.bkjob.repository.SavedJobRepository;
import com.hcmut.bkjob.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class JobMapper {
    private final IndustryMapper industryMapper;
    private final UserMapper userMapper;
    private final ApplicationRepository applicationRepository;
    private final AddressMapper addressMapper;
    private final JobViewRepository jobViewRepository;
    private final SavedJobRepository savedJobRepository;
    private final UserRepository userRepository;


    public JobResponse toResponse(Job job) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        boolean isSaved = savedJobRepository.existsByJobSeeker_User_IdAndJob_Id(user.getId(), job.getId());
        boolean isApplied = applicationRepository.existsByJobSeeker_UserIdAndJobId(user.getId(), job.getId());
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
                .viewCount(jobViewRepository.countAllByJobId(job.getId()))
                .applicationCount(applicationRepository.countAllByJobId(job.getId()))
                .recruiter(userMapper.toResponse(job.getRecruiter().getUser()))
                .industry(industryMapper.toResponse(job.getIndustry()))
                .address(addressMapper.toResponse(job.getAddress()))
                .isSaved(isSaved)
                .isApplied(isApplied)
                .build();
    }

    public Job toEntity(JobRequest request, Recruiter recruiter, Industry industry, Address address) {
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
                .status(JobStatus.ACTIVE)
                .applicationDeadline(request.getApplicationDeadline())
                .recruiter(recruiter)
                .industry(industry)
                .address(address)
                .build();
    }

    public void updateEntity(Job job, JobRequest request, Recruiter recruiter, Industry industry, Address address) {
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
        LocalDate newDeadline = request.getApplicationDeadline();
        LocalDate today = LocalDate.now();

        if (newDeadline.isBefore(today)) {
            job.setStatus(JobStatus.INACTIVE);
        } else {
            if(request.getStatus() != null)
                job.setStatus(request.getStatus());
            else
                job.setStatus(JobStatus.ACTIVE);
        }
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setRecruiter(recruiter);
        job.setIndustry(industry);
        job.setAddress(address);
    }

    public JobDocument toDocument(Job job) {
        return JobDocument.builder()
                .id(job.getId().toString())
                .title(job.getTitle())
                .companyName(job.getRecruiter().getCompanyName())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .jobType(job.getJobType().name())
                .workLocation(job.getWorkLocation().name())
                .experienceRequired(job.getExperienceRequired().name())
                .industryName(job.getIndustry().getName())
                .postedDate(job.getCreatedAt())
                .district(job.getAddress().getDistrict())
                .province(job.getAddress().getProvince())
                .recruiterId(job.getRecruiter().getUserId().toString())
                .status(job.getStatus().name())
                .build();
    }
}