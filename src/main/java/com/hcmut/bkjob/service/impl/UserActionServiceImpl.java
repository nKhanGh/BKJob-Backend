package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.request.UserActionRequest;
import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.entity.*;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobMapper;
import com.hcmut.bkjob.mapper.UserActionMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.*;
import com.hcmut.bkjob.service.UserActionService;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserActionServiceImpl implements UserActionService {
    UserActionRepository userActionRepository;
    UserActionMapper userActionMapper;
    UserRepository userRepository;
    JobSeekerRepository jobSeekerRepository;
    RecruiterRepository recruiterRepository;
    JobRepository jobRepository;
    ObjectMapper objectMapper;
    IndustryRepository industryRepository;
    AddressRepository addressRepository;
    UserMapper userMapper;
    JobMapper jobMapper;

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserActionResponse create(AdminActionRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        UserAction adminAction = UserAction.builder()
                .actor(userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                .reason(request.getReason())
                .targetId(request.getTargetId())
                .targetType(request.getTargetType())
                .actionType(request.getActionType())
                .build();
        return userActionMapper.toResponse(userActionRepository.save(adminAction));
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserActionResponse getById(UUID id) {
        UserAction userAction = userActionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ADMIN_ACTION_NOT_FOUND));
        return  userActionMapper.toResponse(userAction);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserActionResponse> getAll() {
        return userActionRepository.findAll().stream().map(userActionMapper::toResponse).toList();
    }


    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public AdminActionDashboardResponse getAdminActionsFiltered(AdminActionFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<UserAction> baseSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("actorType"), UserType.ADMIN));
            if(filter.getTargetType() != null){
                predicates.add(cb.equal(root.get("targetType"), filter.getTargetType()));
            }

            if (filter.getActionType() != null){
                predicates.add(cb.equal(root.get("actionType"), filter.getActionType()));
            }

            if (filter.getFromDate() != null) {
                Instant from = filter.getFromDate().atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            if (filter.getToDate() != null) {
                Instant to = filter.getToDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.lessThan(root.get("createdAt"), to));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };


        Specification<UserAction> keywordSpec = null;

        if (filter.getKeyword() != null && !filter.getKeyword().trim().isEmpty()) {
            String keyword = filter.getKeyword().trim();

            List<UUID> jobIds;
            List<UUID> seekerUserIds = Collections.emptyList();
            List<UUID> recruiterUserIds = Collections.emptyList();

            if (keyword.contains("@")) {
                jobIds = Collections.emptyList();
                List<User> users = userRepository.findAllByEmailContainingIgnoreCase(keyword);
                seekerUserIds = users.stream()
                        .filter(u -> u.getType() == UserType.JOB_SEEKER)
                        .map(User::getId)
                        .toList();
                recruiterUserIds = users.stream()
                        .filter(u -> u.getType() == UserType.RECRUITER)
                        .map(User::getId)
                        .toList();
            } else {
                jobIds = jobRepository.findAllByTitleContainingIgnoreCase(keyword)
                        .stream().map(Job::getId).toList();

                seekerUserIds = jobSeekerRepository.findAllByFullNameContainingIgnoreCase(keyword)
                        .stream().map(js -> js.getUser().getId()).toList();

                recruiterUserIds = recruiterRepository.findAllByCompanyNameContainingIgnoreCase(keyword)
                        .stream().map(r -> r.getUser().getId()).toList();
            }

            if (jobIds.isEmpty() && seekerUserIds.isEmpty() && recruiterUserIds.isEmpty()) {
                return buildEmptyAdminActionResponse(size);
            }

            List<UUID> finalSeekerUserIds = seekerUserIds;
            List<UUID> finalRecruiterUserIds = recruiterUserIds;
            keywordSpec = (root, query, cb) -> {
                List<Predicate> orPreds = new ArrayList<>();

                if (!jobIds.isEmpty()) {
                    Predicate pTypeJob = cb.equal(root.get("targetType"), ReportType.JOB);
                    Predicate pInJob = root.get("targetId").in(jobIds);
                    orPreds.add(cb.and(pTypeJob, pInJob));
                }
                if (!finalSeekerUserIds.isEmpty()) {
                    Predicate pTypeSeeker = cb.equal(root.get("targetType"), ReportType.JOB_SEEKER);
                    Predicate pInSeeker = root.get("targetId").in(finalSeekerUserIds);
                    orPreds.add(cb.and(pTypeSeeker, pInSeeker));
                }
                if (!finalRecruiterUserIds.isEmpty()) {
                    Predicate pTypeRecruiter = cb.equal(root.get("targetType"), ReportType.RECRUITER);
                    Predicate pInRec = root.get("targetId").in(finalRecruiterUserIds);
                    orPreds.add(cb.and(pTypeRecruiter, pInRec));
                }

                return cb.or(orPreds.toArray(new Predicate[0]));
            };
        }
        Specification<UserAction> finalSpec = (keywordSpec == null) ? baseSpec : baseSpec.and(keywordSpec);

        List<UserAction> allMatching = userActionRepository.findAll(finalSpec);

        long deleteCount = allMatching.stream()
                .filter(a -> a.getActionType() == UserActionType.DELETE).count();
        long updateCount = allMatching
                .stream().filter(a -> a.getActionType() == UserActionType.UPDATE).count();
        long restoreCount = allMatching.stream().filter(a -> a.getActionType() == UserActionType.RESTORE).count();

        Page<UserAction> pageResult = userActionRepository.findAll(finalSpec, pageable);
        List<UserActionResponse> items = pageResult.getContent()
                .stream()
                .map(userActionMapper::toResponse)
                .toList();

        PageResponse<UserActionResponse> pageResponse = PageResponse.<UserActionResponse>builder()
                .items(items)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
        return AdminActionDashboardResponse.builder()
                .page(pageResponse)
                .deleteCount(deleteCount)
                .updateCount(updateCount)
                .restoreCount(restoreCount)
                .build();
    }

    private AdminActionDashboardResponse buildEmptyAdminActionResponse(int size) {
        PageResponse<UserActionResponse> emptyPage =
                PageResponse.<UserActionResponse>builder()
                        .items(Collections.emptyList())
                        .page(0)
                        .size(size)
                        .totalPages(0)
                        .totalElements(0)
                        .build();
        return AdminActionDashboardResponse.builder()
                .page(emptyPage)
                .deleteCount(0)
                .updateCount(0)
                .restoreCount(0)
                .build();
    }

    @Override
    public UserActionResponse logAction(UserActionRequest request) {
        UserAction userAction = userActionMapper.toEntity(request);
        return userActionMapper.toResponse(userActionRepository.save(userAction));
    }

    @Override
    @Transactional
    public void rollbackAction(UUID actionId, String reason) {
        UserAction action = userActionRepository.findById(actionId).orElseThrow(() -> new AppException(ErrorCode.ADMIN_ACTION_NOT_FOUND));
        ReportType targetType = action.getTargetType();
        String oldJson = action.getOldData();
        String newJson = null;
        String actorEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User actor = userRepository.findByEmail(actorEmail).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        try{
            if (oldJson == null || oldJson.isBlank()) {
                if (targetType == ReportType.JOB_SEEKER ||  targetType == ReportType.RECRUITER) {
                    UUID userId = action.getTargetId();
                    User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
                    user.setStatus(UserStatus.ACTIVE);
                    userRepository.save(user);
                } else if (targetType == ReportType.JOB) {
                    UUID jobId = action.getTargetId();
                    Job job = jobRepository.findById(jobId).orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));
                    job.setStatus(JobStatus.ACTIVE);
                    jobRepository.save(job);
                }
            } else {
                switch (targetType) {
                    case JOB -> {
                        UUID jobId = action.getTargetId();
                        Job job = jobRepository.findById(jobId)
                                .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND));
                        newJson = objectMapper.writeValueAsString(jobMapper.toResponse(job));
                        JobResponse old = objectMapper.readValue(oldJson, JobResponse.class);

                        job.setTitle(old.getTitle());
                        job.setDescription(old.getDescription());
                        job.setRequirements(old.getRequirements());
                        job.setBenefits(old.getBenefits());
                        job.setSalaryMin(old.getSalaryMin());
                        job.setSalaryMax(old.getSalaryMax());
                        job.setJobType(old.getJobType());
                        job.setWorkLocation(old.getWorkLocation());
                        job.setExperienceRequired(old.getExperienceRequired());
                        job.setYearExperienceRequired(old.getYearExperienceRequired());
                        job.setEducationRequired(old.getEducationRequired());
                        job.setSkillRequired(old.getSkillRequired());
                        job.setStatus(old.getStatus());
                        job.setApplicationDeadline(old.getApplicationDeadline());

                        if (old.getIndustry() != null && old.getIndustry().getId() != null) {
                            Industry industry = industryRepository.findById(old.getIndustry().getId())
                                    .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));
                            job.setIndustry(industry);
                        }

                        if (old.getAddress() != null && old.getAddress().getId() != null) {
                            Address address = addressRepository.findById(old.getAddress().getId())
                                    .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
                            job.setAddress(address);
                        }
                        jobRepository.save(job);
                    }

                    case RECRUITER -> {
                        UserResponse old = objectMapper.readValue(oldJson, UserResponse.class);
                        User user = userRepository.findById(old.getId())
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
                        newJson = objectMapper.writeValueAsString(userMapper.toResponse(user));

                        Recruiter recruiter = user.getRecruiter();
                        RecruiterResponse dto = old.getRecruiterResponse();

                        recruiter.setCompanyName(dto.getCompanyName());
                        recruiter.setDescription(dto.getDescription());

                        if (dto.getAddress() != null) {
                            Address address = addressRepository.findById(dto.getAddress().getId())
                                    .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
                            recruiter.setAddress(address);
                        }

                        user.setAvatarUrl(old.getAvatarUrl());

                        recruiterRepository.save(recruiter);
                        userRepository.save(user);
                    }

                    case JOB_SEEKER -> {
                        UserResponse old = objectMapper.readValue(oldJson, UserResponse.class);
                        User user = userRepository.findById(old.getId())
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
                        newJson = objectMapper.writeValueAsString(userMapper.toResponse(user));

                        JobSeeker jobSeeker = user.getJobSeeker();
                        JobSeekerResponse dto = old.getSeekerResponse();

                        jobSeeker.setFullName(dto.getFullName());
                        jobSeeker.setBio(dto.getBio());
                        jobSeeker.setSkills(dto.getSkills());
                        jobSeeker.setLanguages(dto.getLanguages());
                        jobSeeker.setYearExperience(dto.getYearExperience());

                        jobSeeker.setCv(dto.getCv());
                        user.setAvatarUrl(old.getAvatarUrl());

                        jobSeekerRepository.save(jobSeeker);
                        userRepository.save(user);
                    }

                    default -> throw new AppException(ErrorCode.REPORT_TYPE_NOT_FOUND);
                }
            }
            logAction(UserActionRequest.builder()
                    .actionType(UserActionType.RESTORE)
                    .actorType(actor.getType())
                    .actorId(actor.getId())
                    .targetType(targetType)
                    .targetId(action.getTargetId())
                    .reason(reason)
                    .oldData(newJson)
                    .build());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
