package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.enums.JobType;
import com.hcmut.bkjob.enums.WorkLocation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobUpdateRequest {
    private String title;
    private String description;
    private List<String> requirements;
    private String benefits;
    private Double salaryMin;
    private Double salaryMax;

    private JobType jobType;
    private WorkLocation workLocation;

    private Experience experienceRequired;
    private Integer yearExperienceRequired;

    private String educationRequired;
    private List<String> skillRequired;

    private JobStatus status;
    private LocalDate applicationDeadline;

    private UUID industryId;
    private UUID addressId;

    private String reason; // Admin reason
}

