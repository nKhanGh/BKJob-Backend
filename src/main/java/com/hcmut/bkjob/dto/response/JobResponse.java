package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.enums.JobType;
import com.hcmut.bkjob.enums.WorkLocation;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class JobResponse {
    private UUID id;
    private String title;
    private String description;
    private List<String> requirements;
    private String benefits;
    private Double salaryMin;
    private Double salaryMax;
    private JobType jobType;
    private WorkLocation workLocation;
    private Experience experienceRequired;
    private int yearExperienceRequired;
    private String educationRequired;
    private List<String> skillRequired;
    private JobStatus status;
    private LocalDate applicationDeadline;
    private Integer viewCount;
    private Integer applicationCount;

    private boolean isSaved;
    private boolean isApplied;

    private UserResponse recruiter;

    private IndustryResponse industry;

    private AddressResponse address;
}