package com.hcmut.bkjob.dto;

import com.hcmut.bkjob.enums.WorkLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RecommendedJob {
    UUID jobId;
    String title;
    String companyName;
    Double salaryMin;
    Double salaryMax;
    WorkLocation workLocation;
    Double matchScore;
    String matchReason;
    List<String> matchSkills;
    LocalDateTime recommendedAt;
}
