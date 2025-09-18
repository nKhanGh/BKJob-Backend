package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.enums.ApplicationStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.ApplicationMapper;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    @Override
    public ApplicationResponse applyJob(UUID jobId, UUID jobSeekerId, String coverLetter, MultipartFile cvFile) {
        String filePath = fileService.saveFile(cvFile);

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
    public List<ApplicationResponse> getAllByJob(UUID jobId) {
        return applicationRepository.findAllByJobId(jobId)
                .stream()
                .map(applicationMapper::toResponse)
                .toList();
    }

    public List<ApplicationResponse> getAllByJobSeeker(UUID jobSeekerId) {
        return applicationRepository.findAllByJobSeeker_UserId(jobSeekerId)
                .stream()
                .map(applicationMapper::toResponse)
                .toList();
    }
}