package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobSeekerStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JobSeekerUpdateRequest {
     String fullName;
     String gender;
     String bio;
     LocalDate dob;
     Experience experience;
     int yearExperience;
     JobSeekerStatus jobStatus;
     List<String> skills;
     List<String> languages;
     String reason;
}
