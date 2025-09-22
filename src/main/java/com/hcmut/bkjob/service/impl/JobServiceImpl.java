package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.repository.IndustryRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSearchRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.service.JobService;
import com.hcmut.bkjob.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final IndustryRepository industryRepository;
    private final JobMapper jobMapper;
    private final PageMapper pageMapper;
    private final UserService userService;
    private final ElasticsearchTemplate elasticsearchTemplate;
    private final JobSearchRepository jobSearchRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public PageResponse<JobResponse> searchJobs(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size);
        NativeQuery query;
        if (keyword != null && !keyword.isBlank()) {
            query = NativeQuery.builder()
                    .withQuery(q -> q
                        .multiMatch(m -> m
                            .fields("title^2", "companyName")
                            .query(keyword)
                            .fuzziness("AUTO")
                            .minimumShouldMatch("70%")
                        ))
                    .withPageable(pageable)
                    .build();
        } else {
            query = NativeQuery.builder()
                    .withQuery(q -> q.matchAll(m -> m))
                    .withPageable(pageable)
                    .build();
        }

        SearchHits<JobDocument> searchHits = elasticsearchTemplate.search(query, JobDocument.class);

        List<UUID> jobIds = searchHits.getSearchHits().stream()
                .map(hit -> hit.getContent().getId())
                .toList();

        List<Job> jobs = jobRepository.findAllById(jobIds);

        long totalHits = searchHits.getTotalHits();

        return PageResponse.<JobResponse>builder()
                .items(jobs.stream().map(jobMapper::toResponse).toList())
                .page(page)
                .size(size)
                .totalElements(totalHits)
                .totalPages((int) Math.ceil((double) totalHits / (double) size))
                .build();
    }

    @Override
    @Transactional
    public JobResponse createJob(JobRequest request) {
        UUID userId = userService.getMyInfo().getId();
        Recruiter recruiter = recruiterRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.RECRUITER_NOT_FOUND));
        Industry industry = industryRepository.findById(request.getIndustryId())
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));

        Job job = jobMapper.toEntity(request, recruiter, industry);

        Job savedJob = jobRepository.save(job);

        // Lưu vào Elasticsearch
        JobDocument jobDocument = jobMapper.toDocument(savedJob);
//        jobSearchRepository.save(jobDocument);
        kafkaTemplate.send("save-job-to-elastic-search", jobDocument);

        return jobMapper.toResponse(savedJob);
    }

    @Override
    public PageResponse<JobResponse> getAllJobs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<JobResponse> jobPage = jobRepository.findAll(pageable)
                .map(jobMapper::toResponse);

        return pageMapper.toPageResponse(jobPage);
    }

    @Override
    public PageResponse<JobResponse> getJobsByIndustry(UUID industryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<JobResponse> jobPage = jobRepository.findByIndustryId(industryId, pageable)
                .map(jobMapper::toResponse);

        return pageMapper.toPageResponse(jobPage);
    }

    @Override
    public JobResponse getJobById(UUID id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));
        return jobMapper.toResponse(job);
    }

//    @Override
//    public JobResponse createJob(JobRequest request) {
//        Recruiter recruiter = recruiterRepository.findById(request.getRecruiterId())
//                .orElseThrow(() -> new AppException(ErrorCode.RECRUITER_NOT_FOUND));
//        Industry industry = industryRepository.findById(request.getIndustryId())
//                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));
//
//        Job job = jobMapper.toEntity(request, recruiter, industry);
//        return jobMapper.toResponse(jobRepository.save(job));
//    }


    @Override
    public List<JobResponse> createJobs(List<JobRequest> requests) {
        return requests.stream().map(this::createJob).toList();
    }

    @Override
    public JobResponse updateJob(UUID id, JobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));

        Recruiter recruiter = recruiterRepository.findById(request.getRecruiterId())
                .orElseThrow(() -> new AppException(ErrorCode.RECRUITER_NOT_FOUND));
        Industry industry = industryRepository.findById(request.getIndustryId())
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));

        jobMapper.updateEntity(job, request, recruiter, industry);
        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    public void deleteJob(UUID id) {
        jobRepository.deleteById(id);
    }

    @Override
    public void migrateAllJobsToElastic() {
        List<Job> allJobs = jobRepository.findAll();

        List<JobDocument> elasticJobs = allJobs.stream()
                .map(jobMapper::toDocument).toList();
        jobSearchRepository.saveAll(elasticJobs);
    }
}