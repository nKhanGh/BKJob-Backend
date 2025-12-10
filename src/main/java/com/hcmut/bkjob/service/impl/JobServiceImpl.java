package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequest;
import com.hcmut.bkjob.dto.request.JobSearchRequestForRecruiter;
import com.hcmut.bkjob.dto.request.UserActionRequest;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.*;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.repository.*;
import com.hcmut.bkjob.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.lang.annotation.Native;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "JOB-SERVICE")
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final IndustryRepository industryRepository;
    private final AddressRepository addressRepository;
    private final JobMapper jobMapper;
    private final PageMapper pageMapper;
    private final UserService userService;
    private final ElasticsearchTemplate elasticsearchTemplate;
    private final JobDocumentRepository jobDocumentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisService redisService;
    private final ObjectMapper objectMapper;
    private final JobSearchService jobSearchService;
    private final JobViewService jobViewService;
    private final UserRepository userRepository;
    private final UserActionService userActionService;
    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;

    @Override
    public PageResponse<JobResponse> searchJobs(int page, int size, JobSearchRequest request, Instant postedAfter)
            throws JsonProcessingException {
        // Build cache key với hash của request
        String requestHash;
        try {
            requestHash = DigestUtils.md5DigestAsHex(
                objectMapper.writeValueAsBytes(request)
            );
        } catch (Exception e) {
            requestHash = String.valueOf(request.hashCode());
        }
        String cacheKey = String.format("search:jobs:%d:%d:%s", page, size, requestHash);

        // 1. Check cache trước
        String cached = redisService.getValue(cacheKey);
        if (cached != null) {
            return objectMapper.readValue(cached, new TypeReference<>() {});
        }

        // 2. Build query
        Pageable pageable = PageRequest.of(page, size);
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> {
                    // Keyword search
                    if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                        b.should(s -> s.match(m -> m
                                .field("title")
                                .query(request.getKeyword())
                                .fuzziness("AUTO")
                                .minimumShouldMatch("70%")
                                .boost(3.0f)
                        ));
                        b.should(s -> s.match(m -> m
                                .field("companyName")
                                .query(request.getKeyword())
                                .fuzziness("AUTO")
                                .minimumShouldMatch("70%")
                                .boost(2.0f)
                        ));
                        b.minimumShouldMatch("1");
                    }
                    // Salary range
                    if (request.getSalaryMin() != null) {
                        b.filter(f -> f.range(r -> r.number(n -> {
                            n.field("salaryMin");
                            n.gte(request.getSalaryMin());
                            return n;
                        })));
                    }
                    if (request.getSalaryMax() != null) {
                        b.filter(f -> f.range(r -> r.number(n -> {
                            n.field("salaryMax");
                            n.lte(request.getSalaryMax());
                            return n;
                        })));
                    }

                    // Filters (jobType, workLocation, experienceRequired, industryName)
                    if (request.getJobType() != null && !request.getJobType().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("jobType")
                                .value(request.getJobType())));
                    }
                    if (request.getWorkLocation() != null && !request.getWorkLocation().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("workLocation")
                                .value(request.getWorkLocation())));
                    }
                    if (request.getExperienceRequired() != null && !request.getExperienceRequired().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("experienceRequired")
                                .value(request.getExperienceRequired())));
                    }
                    if (request.getIndustryName() != null && !request.getIndustryName().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("industryName")
                                .value(request.getIndustryName())));
                    }
                    // Post date range
                    if (postedAfter != null) {
                        log.info("Posted after: {}", postedAfter); // sẽ log dạng 2025-09-22T16:00:00Z

                        b.filter(f -> f.range(r -> r.date(d -> d
                                .field("postedDate")
                                .gte(postedAfter.toString())   // ES mapping date_time hiểu ISO-8601
                        )));
                    }

                    if (request.getDistrict() != null && !request.getDistrict().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("district")
                                .value(request.getDistrict())));
                    }
                    if (request.getProvince() != null && !request.getProvince().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("province")
                                .value(request.getProvince())));
                    }

                    return b;
                }))
                .withPageable(pageable)
                .build();

        // 3. Thực thi query
        SearchHits<JobDocument> searchHits = elasticsearchTemplate.search(query, JobDocument.class);

        List<UUID> jobIds = searchHits.getSearchHits().stream()
                .map(hit -> UUID.fromString(hit.getContent().getId()))
                .toList();

        List<Job> jobs = jobRepository.findAllById(jobIds);

        long totalHits = searchHits.getTotalHits();

        PageResponse<JobResponse> response = PageResponse.<JobResponse>builder()
                .items(jobs.stream().map(jobMapper::toResponse).toList())
                .page(page)
                .size(size)
                .totalElements(totalHits)
                .totalPages((int) Math.ceil((double) totalHits / (double) size))
                .build();

        // 4. Lưu vào Redis (comment để test)
//        redisService.setValue(cacheKey, objectMapper.writeValueAsString(response), 5, TimeUnit.MINUTES);

        // 5. Lưu vào jobSearch
        UUID userId = userService.getMyInfo().getId();
        jobSearchService.logSearch(userId, request);

        return response;
    }

    @Override
    public PageResponse<JobResponse> searchJobsForRecruiter(int page, int size, JobSearchRequestForRecruiter request) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getType() != UserType.RECRUITER)
            throw new AppException(ErrorCode.UNAUTHORIZATION);

        Pageable pageable = PageRequest.of(page, size);

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> {

                    b.filter(f -> f.term(t -> t
                            .field("recruiterId")
                            .value(user.getId().toString())
                    ));


                    if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                        b.must(m -> m.match(mt -> mt
                                .field("title")
                                .query(request.getKeyword())
                                .fuzziness("AUTO")
                                .minimumShouldMatch("70%")
                        ));
                    }

                    if (request.getStatus() != null && !request.getStatus().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("status")
                                .value(request.getStatus())
                        ));
                    }

                    if (request.getType() != null && !request.getType().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("jobType")
                                .value(request.getType())
                        ));
                    }

                    if (request.getWorkLocation() != null && !request.getWorkLocation().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("workLocation")
                                .value(request.getWorkLocation())
                        ));
                    }
                    return b;
                }))
                .withPageable(pageable)
                .build();

        SearchHits<JobDocument> searchHits = elasticsearchTemplate.search(query, JobDocument.class);

        if (searchHits.isEmpty()) {
            return PageResponse.<JobResponse>builder()
                    .items(List.of())
                    .page(page)
                    .size(size)
                    .totalElements(0)
                    .totalPages(0)
                    .build();
        }

        List<UUID> orderedIds = searchHits.getSearchHits()
                .stream()
                .map(hit -> UUID.fromString(hit.getContent().getId()))
                .toList();

        List<Job> jobs = jobRepository.findAllById(orderedIds);

        long totalHits = searchHits.getTotalHits();

        return PageResponse.<JobResponse>builder()
                .items(jobs.stream().map(jobMapper::toResponse).toList())
                .page(page)
                .size(size)
                .totalElements(totalHits)
                .totalPages((int) Math.ceil((double) totalHits / size))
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
        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        Job job = jobMapper.toEntity(request, recruiter, industry, address);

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

        UUID userId = userService.getMyInfo().getId();
        jobViewService.logView(userId, job.getId());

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
    @Transactional
    public JobResponse updateJob(UUID id, JobRequest request) throws JsonProcessingException {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));
        String actorEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User actor = userRepository.findByEmail(actorEmail).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if(actor.getType() != UserType.ADMIN && !Objects.equals(actor.getId(), job.getRecruiter().getUserId())){
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }
        Industry industry = industryRepository.findById(request.getIndustryId())
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));
        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        // Cập nhật entity trong DB
        String oldJobString = objectMapper.writeValueAsString(jobMapper.toResponse(job));
        jobMapper.updateEntity(job, request, job.getRecruiter(), industry, address);
        Job updatedJob = jobRepository.save(job);

        // Cập nhật tương ứng trong Elasticsearch
        JobDocument updatedDoc = jobMapper.toDocument(updatedJob);
        jobDocumentRepository.save(updatedDoc);
        userActionService.logAction(UserActionRequest.builder()
                .actorId(actor.getId())
                .targetId(job.getId())
                .targetType(ReportType.JOB)
                .actorType(actor.getType())
                .actionType(UserActionType.UPDATE)
                .reason(request.getReason())
                .oldData(oldJobString)
                .build());
        return jobMapper.toResponse(updatedJob);
    }

    @Override
    public void deleteJob(UUID id) {
        UUID actorId = userService.getMyInfo().getId();
        if(actorId != id)
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        jobRepository.deleteById(id);
        jobDocumentRepository.deleteById(id.toString());
    }

    @Override
    public void migrateAllJobsToElastic() {
        jobDocumentRepository.deleteAll();
        List<Job> allJobs = jobRepository.findAll();

        List<JobDocument> elasticJobs = allJobs.stream()
                .map(jobMapper::toDocument).toList();
        log.info(elasticJobs.get(0).getRecruiterId().toString());
        jobDocumentRepository.saveAll(elasticJobs);
    }

    @Override
    public void inactiveJob(UUID id, String reason) {
        UserResponse actor = userService.getMyInfo();
        boolean isAdmin = actor.getType() == UserType.ADMIN;
        Job job = jobRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));
        boolean isOwner = actor.getId().equals(job.getRecruiter().getUserId());
        if(!isAdmin && !isOwner)
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        job.setStatus(JobStatus.INACTIVE);
        jobRepository.save(job);

        if (isAdmin) {
            userActionService.logAction(
                    UserActionRequest.builder()
                            .actorId(actor.getId())
                            .targetId(job.getId())
                            .targetType(ReportType.JOB)
                            .actorType(UserType.ADMIN)
                            .actionType(UserActionType.DELETE)
                            .reason(reason)
                            .oldData(null)
                            .build()
            );
        }
    }


    @Override
    public List<JobResponse> getRelativeJobByUserApplication(UUID userId) {
        List<Application> applications = applicationRepository.findByJobSeeker_UserId(userId);
        if (applications.isEmpty()) {
            return List.of();
        }

        Set<UUID> appliedJobIds = applications.stream()
                .map(a -> a.getJob().getId())
                .collect(Collectors.toSet());

        Set<UUID> industryIds = applications.stream()
                .map(a -> a.getJob().getIndustry().getId())
                .collect(Collectors.toSet());

        Set<String> jobTypes = applications.stream()
                .map(a -> a.getJob().getJobType().name())
                .collect(Collectors.toSet());

        Set<String> skills = applications.stream()
                .flatMap(a -> a.getJob().getSkillRequired().stream())
                .collect(Collectors.toSet());

        String industryCsv = industryIds.isEmpty() ? ""
                : industryIds.stream()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        String jobTypesCsv = jobTypes.isEmpty() ? ""
                : String.join(",", jobTypes);

        String skillsJson;
        try {
            skillsJson = new ObjectMapper().writeValueAsString(skills);
            if (skills.isEmpty()) {
                skillsJson = "[]";
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        String excludeCsv = appliedJobIds.isEmpty() ? ""
                : appliedJobIds.stream()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        List<String> jobIdStrings = jobRepository.findRelatedJobIdsForUser(
                industryCsv,
                jobTypesCsv,
                skillsJson,
                excludeCsv,
                userId
        );


        if (jobIdStrings.isEmpty()) {
            return List.of();
        }

        List<UUID> jobIds = jobIdStrings.stream()
                .map(UUID::fromString)
                .collect(Collectors.toList());

        Collections.shuffle(jobIds);

        List<UUID> selectedIds = jobIds.stream()
                .limit(10)
                .toList();

        return jobRepository.findAllById(selectedIds).stream()
                .map(jobMapper::toResponse)
                .toList();
    }


    @Override
    public List<JobResponse> getRelativeJobByJob(UUID jobId) {
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));

        UUID industry = job.getIndustry().getId();
        JobType jobType = job.getJobType();

        List<Job> relatedJobs = jobRepository.findRandomRelatedJobsByJob(industry, jobType, jobId, PageRequest.of(0, 10));

        return relatedJobs.stream().map(jobMapper::toResponse)
                .toList();
    }

    @Override
    public List<JobResponse> getRelativeJobBySavedJobs(UUID userId) {
        List<SavedJob> savedJobs = savedJobRepository.findByJobSeeker_User_Id(userId);
        if (savedJobs.isEmpty()) {
            return List.of();
        }
        Set<UUID> setIndustryId = savedJobs.stream().map(s -> s.getJob().getIndustry().getId()).collect(Collectors.toSet());
        List<Job> results = jobRepository.findRandomRelatedJobsByJobs(setIndustryId.stream().toList(), PageRequest.of(0,10));
        return results.stream().map(jobMapper::toResponse).toList();
    }

    @Override
    public List<JobResponse> getActiveJobByRecruiter(UUID recruiterId) {
        return jobRepository.findByRecruiter_UserIdAndStatus(recruiterId, JobStatus.ACTIVE, PageRequest.of(0,10)).getContent()
                .stream().map(jobMapper::toResponse).toList();
    }
}