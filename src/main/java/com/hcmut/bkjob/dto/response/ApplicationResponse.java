package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class ApplicationResponse {
    private UUID id;
    private String coverLetter;
    private ApplicationStatus status;
    private String cv;
    private UserResponse jobSeeker;

    private JobResponse job;

    private Instant createdAt;
    private Instant updatedAt;
}