package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.enums.ApplicationStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ApplicationService {
    ApplicationResponse applyJob(UUID jobId, UUID jobSeekerId, String coverLetter, MultipartFile cvFile);
    ApplicationResponse updateApplicationStatus(UUID id, ApplicationStatus status);
    void delete(UUID id);
    ApplicationResponse getById(UUID id);
    List<ApplicationResponse> getAllByJob(UUID jobId);
    List<ApplicationResponse> getAllByJobSeeker(UUID jobSeekerId);
}