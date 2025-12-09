package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ApplicationFilterRequest;
import com.hcmut.bkjob.dto.request.ApplicationRecruiterFilterRequest;
import com.hcmut.bkjob.dto.request.UserFilterRequest;
import com.hcmut.bkjob.dto.response.ApplicationDashboardResponse;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.dto.response.UserDashboardResponse;
import com.hcmut.bkjob.enums.ApplicationStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface ApplicationService {
    ApplicationResponse applyJob(UUID jobId, UUID jobSeekerId, String coverLetter, MultipartFile cvFile) throws IOException;

    ApplicationResponse updateApplicationStatus(UUID id, ApplicationStatus status);

    void delete(UUID id);

    ApplicationResponse getById(UUID id);

    PageResponse<ApplicationResponse> getAllByJob(UUID jobId, int page, int size);

    PageResponse<ApplicationResponse> getAllByJobSeeker(UUID jobSeekerId, int page, int size);

    PageResponse<ApplicationResponse> getAll(int page, int size);

    List<JobResponse> getTopAppliedJobs(int days, int limit);

    PageResponse<ApplicationResponse> getAllByRecruiter(UUID recruiterId, int page, int size);

    PageResponse<ApplicationResponse> getFilterApplications(ApplicationFilterRequest request, int page, int size);
    PageResponse<ApplicationResponse> getFilterApplicationsForRecruiter(ApplicationRecruiterFilterRequest request, int page, int size);
    ApplicationDashboardResponse getApplicationDashboard();
}