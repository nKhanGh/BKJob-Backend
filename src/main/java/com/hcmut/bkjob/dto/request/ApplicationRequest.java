package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.ApplicationStatus;
import lombok.*;

import java.util.UUID;

@Data
public class ApplicationRequest {
    private String coverLetter;
    private ApplicationStatus status;
    private Double salaryExpect;
    private String cv;
    private UUID jobSeekerId;
    private UUID jobId;
}