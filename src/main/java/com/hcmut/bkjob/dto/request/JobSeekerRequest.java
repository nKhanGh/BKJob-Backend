package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobSeekerStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class JobSeekerRequest {
    private UUID userId;
    @NotEmpty
    @NotNull
    private String fullName;
    private String gender;  
    private String bio;
    private LocalDate dob;
    private Experience experience;
    private int yearExperience;
    private JobSeekerStatus jobStatus;
    private List<String> skills;
    private List<String> languages;
}