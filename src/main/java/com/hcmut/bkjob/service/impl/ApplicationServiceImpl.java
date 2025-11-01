package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.enums.ApplicationStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.ApplicationMapper;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final JobRepository jobRepository;
    private final ApplicationMapper applicationMapper;
    private final FileService fileService;
    private final PageMapper pageMapper;
    private final JobMapper jobMapper;

    @Override
    public ApplicationResponse applyJob(UUID jobId, UUID jobSeekerId, String coverLetter, MultipartFile cvFile) {
        String filePath = null;
        if(!(cvFile == null || cvFile.isEmpty()))
            filePath = fileService.saveFile(cvFile);

        JobSeeker jobSeeker = jobSeekerRepository.findById(jobSeekerId)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));

        Application application = Application.builder()
                .coverLetter(coverLetter)
                .status(ApplicationStatus.PENDING)
                .cv(filePath)
                .jobSeeker(jobSeeker)
                .job(job)
                .build();

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    public ApplicationResponse updateApplicationStatus(UUID id, ApplicationStatus status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.APPLICATION_NOT_FOUND));

        application.setStatus(status);

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    public void delete(UUID id) {
        applicationRepository.deleteById(id);
    }

    @Override
    public ApplicationResponse getById(UUID id) {
        return applicationRepository.findById(id)
                .map(applicationMapper::toResponse)
                .orElseThrow(() -> new AppException(ErrorCode.APPLICATION_NOT_FOUND));
    }

    @Override
    public PageResponse<ApplicationResponse> getAllByJob(UUID jobId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationResponse> applicationPage = applicationRepository.findAllByJobId(jobId, pageable)
                .map(applicationMapper::toResponse);

        return pageMapper.toPageResponse(applicationPage);
    }

    @Override
    public PageResponse<ApplicationResponse> getAllByJobSeeker(UUID jobSeekerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationResponse> applicationPage = applicationRepository.findAllByJobSeeker_UserId(jobSeekerId, pageable)
                .map(applicationMapper::toResponse);

        return pageMapper.toPageResponse(applicationPage);
    }

    @Override
    public List<JobResponse> getTopAppliedJobs(int days, int limit) {
        Instant fromDate = Instant.now().minus(days, ChronoUnit.DAYS);
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> result = applicationRepository.getTopAppliedJobs(fromDate, pageable);
        List<UUID> jobIds = result.stream()
                .map(row -> (UUID) row[0])
                .toList();

        List<Job> jobs = jobRepository.findAllById(jobIds);
        return jobs.stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Override
    public PageResponse<ApplicationResponse> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationResponse> applicationPage = applicationRepository.findAll(pageable).map(applicationMapper::toResponse);
        return pageMapper.toPageResponse(applicationPage);
    }

    @Override
    public PageResponse<ApplicationResponse> getAllByRecruiter(UUID recruiterId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationResponse> applicationPage = applicationRepository.findAllByJob_Recruiter_UserId(recruiterId, pageable)
                .map(applicationMapper::toResponse);

        return pageMapper.toPageResponse(applicationPage);
    }
}