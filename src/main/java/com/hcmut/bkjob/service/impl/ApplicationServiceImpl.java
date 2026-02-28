package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ApplicationFilterRequest;
import com.hcmut.bkjob.dto.request.ApplicationRecruiterFilterRequest;
import com.hcmut.bkjob.dto.request.NotificationRequest;
import com.hcmut.bkjob.dto.response.ApplicationDashboardResponse;
import com.hcmut.bkjob.dto.response.ApplicationResponse;
import com.hcmut.bkjob.dto.response.JobResponse;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.ApplicationMapper;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.ApplicationRepository;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ApplicationService;
import com.hcmut.bkjob.service.FileService;
import com.hcmut.bkjob.service.NotificationService;
import com.hcmut.bkjob.service.S3Service;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.hibernate.type.internal.UserTypeSqlTypeAdapter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final JobRepository jobRepository;
    private final ApplicationMapper applicationMapper;
    private final PageMapper pageMapper;
    private final JobMapper jobMapper;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final S3Service s3Service;
    private final NotificationService notificationService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public ApplicationResponse applyJob(UUID jobId, UUID jobSeekerId, String coverLetter, MultipartFile cvFile) throws IOException {
        String filePath = null;
        if(!(cvFile == null || cvFile.isEmpty()))
            filePath = s3Service.uploadFile(cvFile, FolderName.bkjobCv);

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
        application = applicationRepository.save(application);

        kafkaTemplate.send("notification-realtime", NotificationRequest.builder()
                .userId(application.getJobSeeker().getUserId())
                .title("Apply to a job")
                .content("You have apply to a job \"" + application.getJob().getTitle() + "\". You can track your application status and receive updates on the Application page.")
                .referenceType(NotificationReference.APPLICATION)
                .type(NotificationType.APPLICATION_SUBMITTED)
                .referenceId(application.getId())
                .build()
        );

        kafkaTemplate.send("notification-realtime", NotificationRequest.builder()
                .userId(application.getJob().getRecruiter().getUserId())
                .title("Apply to a job")
                .content("Your job \"" + application.getJob().getTitle() + "\" have a new apply by job seeker \"" + application.getJobSeeker().getFullName() + "\". You can track your job application status and receive updates on the Application page.")
                .referenceType(NotificationReference.APPLICATION)
                .type(NotificationType.APPLICATION_RECEIVED)
                .referenceId(application.getId())
                .build());

        return applicationMapper.toResponse(application);
    }

    @Override
    public ApplicationResponse updateApplicationStatus(UUID id, ApplicationStatus status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.APPLICATION_NOT_FOUND));

        application.setStatus(status);

        kafkaTemplate.send("notification-realtime", NotificationRequest.builder()
                .userId(application.getJobSeeker().getUserId())
                .title("Application status - " + application.getStatus().name().toLowerCase())
                .content("Your application to job \"" + application.getJob().getTitle() + "\" has been " + application.getStatus().name().toLowerCase() +". You can track your application status and receive updates on the Application page.")
                .referenceType(NotificationReference.APPLICATION)
                        .type(status.equals(ApplicationStatus.ACCEPTED) ?  NotificationType.APPLICATION_ACCEPTED : NotificationType.APPLICATION_REJECTED)
                .referenceId(application.getId())
                .build()
        );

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


    @Override
    public PageResponse<ApplicationResponse> getFilterApplications(ApplicationFilterRequest request, int page, int size) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        UUID userId = user.getId();


        Pageable pageable = PageRequest.of(page, size);

        Specification<Application> baseSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if(user.getType() == UserType.JOB_SEEKER)
                predicates.add(cb.equal(root.join("jobSeeker", JoinType.LEFT).get("userId"), userId));

            else if (user.getType() == UserType.RECRUITER)
                predicates.add(cb.equal(root.join("job", JoinType.LEFT).join("recruiter", JoinType.LEFT).get("userId"), userId));

            if(request.getApplicationStatus() != null)
                predicates.add(cb.equal(root.get("status"), request.getApplicationStatus()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Specification<Application> keywordSpec = null;

        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {

            String keyword = "%" + request.getKeyword().trim().toLowerCase() + "%";

            keywordSpec = (root, query, cb) -> {

                assert query != null;
                query.distinct(true);

                List<Predicate> orList = new ArrayList<>();

                orList.add(
                        cb.like(cb.lower(root.join("job", JoinType.LEFT).get("title")), keyword)
                );

                if (user.getType() == UserType.JOB_SEEKER) {
                    Predicate recruiter = cb.like(
                            cb.lower(root.join("job", JoinType.LEFT)
                                    .join("recruiter", JoinType.LEFT)
                                    .get("companyName")),
                            keyword
                    );
                    orList.add(recruiter);
                }

                if (user.getType() == UserType.RECRUITER) {
                    Predicate jobSeeker = cb.like(
                            cb.lower(root.join("jobSeeker", JoinType.LEFT).get("fullName")),
                            keyword
                    );
                    orList.add(jobSeeker);
                }

                return cb.or(orList.toArray(new Predicate[0]));
            };
        }


        Specification<Application> specification = keywordSpec == null ? baseSpec : baseSpec.and(keywordSpec);

        Page<Application>  applicationPage = applicationRepository.findAll(specification, pageable);
        List<ApplicationResponse> items = applicationPage.getContent()
                .stream()
                .filter(a -> a.getJobSeeker() != null && a.getJob() != null)
                .map(applicationMapper::toResponse)
                .toList();

        return PageResponse.<ApplicationResponse>builder()
                .page(page)
                .items(items)
                .totalPages(applicationPage.getTotalPages())
                .totalElements(applicationPage.getTotalElements())
                .size(items.size())
                .build();
    }

    @Override
    public ApplicationDashboardResponse getApplicationDashboard() {
        String email =  SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        UUID userId = user.getId();
        long total = 0;
        long pending = 0;
        long accepted = 0;
        long rejected = 0;
        if(user.getType() == UserType.JOB_SEEKER){
             total = applicationRepository.countByJobSeeker_UserId(userId);
             pending =  applicationRepository.countByJobSeeker_UserIdAndStatus(userId, ApplicationStatus.PENDING);
             accepted = applicationRepository.countByJobSeeker_UserIdAndStatus(userId, ApplicationStatus.ACCEPTED);
             rejected = applicationRepository.countByJobSeeker_UserIdAndStatus(userId, ApplicationStatus.REJECTED);
        } else if (user.getType() == UserType.RECRUITER){
            total = applicationRepository.countByRecruiter(userId);
            pending  = applicationRepository.countByJob_Recruiter_UserIdAndStatus(userId, ApplicationStatus.PENDING);
            accepted = applicationRepository.countByJob_Recruiter_UserIdAndStatus(userId, ApplicationStatus.ACCEPTED);
            rejected =  applicationRepository.countByJob_Recruiter_UserIdAndStatus(userId, ApplicationStatus.REJECTED);
        }
        return ApplicationDashboardResponse.builder()
                .acceptedCount(accepted)
                .pendingCount(pending)
                .rejectedCount(rejected)
                .totalCount(total)
                .build();
    }

    @Override
    public PageResponse<ApplicationResponse> getFilterApplicationsForRecruiter(ApplicationRecruiterFilterRequest request, int page, int size) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new  AppException(ErrorCode.USER_NOT_FOUND));
        UUID userId = user.getId();

        Specification<Application> baseSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.join("job", JoinType.LEFT).join("recruiter", JoinType.LEFT).get("userId"), userId));
            predicates.add(cb.isNotNull(root.get("jobSeeker")));

            if(request.getStatus() != null)
                predicates.add(cb.equal(root.get("status"),request.getStatus()));

            if(request.isHasCv()){
                predicates.add(cb.isNotNull(root.get("cv")));
                predicates.add(cb.notEqual(root.get("cv"), ""));
            }

            if(request.isHasCoverLetter()){
                predicates.add(cb.isNotNull(root.get("coverLetter")));
                predicates.add(cb.notEqual(root.get("coverLetter"), ""));
            }

            if(request.getIndustryId() != null){
                predicates.add(cb.equal(root.get("job").get("industry").get("id"), request.getIndustryId()));
            }

            return  cb.and(predicates.toArray(new Predicate[0]));
        };

        Specification<Application> keywordSpec = null;
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            String keyword = "%" + request.getKeyword().trim().toLowerCase() + "%";

            keywordSpec = (root, query, cb) -> {
                assert query != null;
                query.distinct(true);

                List<Predicate> orList = new ArrayList<>();

                orList.add(cb.like(cb.lower(root.join("job", JoinType.LEFT).get("title")), keyword));
                orList.add(cb.like(cb.lower(root.join("jobSeeker", JoinType.LEFT).get("fullName")), keyword));

                return cb.or(orList.toArray(new Predicate[0]));
            };
        }

        Specification<Application>  specification = keywordSpec == null ? baseSpec : baseSpec.and(keywordSpec);

        Page<Application> results = applicationRepository.findAll(specification, PageRequest.of(page, size));
        return PageResponse.<ApplicationResponse>builder()
                .items(results.getContent().stream().filter(a -> a.getJobSeeker() != null && a.getJob() != null).map(applicationMapper::toResponse).toList())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .size(results.getSize())
                .page(page)
                .build();
    }
}