package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.SavedJobResponse;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.SavedJob;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.SavedJobMapper;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.repository.SavedJobRepository;
import com.hcmut.bkjob.service.SavedJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SavedJobServiceImpl implements SavedJobService {
    private final SavedJobRepository savedJobRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final JobRepository jobRepository;
    private final SavedJobMapper savedJobMapper;

    @Override
    @Transactional
    public Map<String, Boolean> toggleSavedJob(UUID userId, UUID jobId) {
        JobSeeker jobSeeker = jobSeekerRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));

        Optional<SavedJob> existingSavedJob = savedJobRepository.findByJobSeekerAndJob(jobSeeker, job);

        if (existingSavedJob.isPresent()) {
            // Đã lưu rồi -> xóa
            savedJobRepository.delete(existingSavedJob.get());
            return Map.of("isSaved", false);
        } else {
            // Chưa lưu -> thêm
            SavedJob savedJob = SavedJob.builder()
                    .jobSeeker(jobSeeker)
                    .job(job)
                    .build();
            savedJobRepository.save(savedJob);

            return Map.of("isSaved", true);
        }
    }

    @Override
    public PageResponse<SavedJobResponse> getSavedJobsByUser(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SavedJob> savedJobs = savedJobRepository.findByJobSeeker_User_Id(userId, pageable);

        return PageResponse.<SavedJobResponse>builder()
                .items(savedJobs.getContent().stream().map(savedJobMapper::toResponse).toList())
                .page(page)
                .size(savedJobs.getSize())
                .totalElements(savedJobs.getTotalElements())
                .totalPages(savedJobs.getTotalPages())
                .build();
    }
}