package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobSeekerStatus;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSeekerResponse {
    private UUID userId;
    private String fullName;
    private String gender;
    private String bio;
    private LocalDate dob;
    private Experience experience;
    private int yearExperience;
    private JobSeekerStatus jobStatus;
    private List<String> skills;
    private List<String> languages;
    private String cv;
}