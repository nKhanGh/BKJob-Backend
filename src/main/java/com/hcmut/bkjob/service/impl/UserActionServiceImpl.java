package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.response.AdminActionDashboardResponse;
import com.hcmut.bkjob.dto.response.UserActionResponse;
import com.hcmut.bkjob.entity.*;
import com.hcmut.bkjob.enums.AdminActionType;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.AdminActionMapper;
import com.hcmut.bkjob.repository.*;
import com.hcmut.bkjob.service.UserActionService;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserActionServiceImpl implements UserActionService {
    UserActionRepository userActionRepository;
    AdminActionMapper adminActionMapper;
    UserRepository userRepository;
    JobSeekerRepository jobSeekerRepository;
    RecruiterRepository recruiterRepository;
    JobRepository jobRepository;
    ObjectMapper objectMapper;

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
        return adminActionMapper.toResponse(userActionRepository.save(adminAction));
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserActionResponse getById(UUID id) {
        UserAction userAction = userActionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ADMIN_ACTION_NOT_FOUND));
        return  adminActionMapper.toResponse(userAction);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserActionResponse> getAll() {
        return userActionRepository.findAll().stream().map(adminActionMapper::toResponse).toList();
    }


    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public AdminActionDashboardResponse getAdminActionsFiltered(AdminActionFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<UserAction> baseSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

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
                .filter(a -> a.getActionType() == AdminActionType.DELETE).count();
        long updateCount = allMatching
                .stream().filter(a -> a.getActionType() == AdminActionType.UPDATE).count();
        long restoreCount = allMatching.stream().filter(a -> a.getActionType() == AdminActionType.RESTORE).count();

        Page<UserAction> pageResult = userActionRepository.findAll(finalSpec, pageable);
        List<UserActionResponse> items = pageResult.getContent()
                .stream()
                .map(adminActionMapper::toResponse)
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
    public UserActionResponse logAction(UUID adminId, UUID targetId, ReportType targetType, AdminActionType actionType, String reason, String oldData) {
        UserAction adminAction = UserAction.builder()
                .actor(userRepository.findById(adminId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                .targetId(targetId)
                .targetType(targetType)
                .actionType(actionType)
                .reason(reason)
                .oldData(oldData)
                .build();
        return adminActionMapper.toResponse(userActionRepository.save(adminAction));

    }

    @Override
    public void rollbackAction(UUID actionId, String reason) {
        UserAction action = userActionRepository.findById(actionId).orElseThrow(() -> new AppException(ErrorCode.ADMIN_ACTION_NOT_FOUND));
        ReportType targetType = action.getTargetType();
        String oldJson = action.getOldData();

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
                    job.setDeletedAt(null);
                    jobRepository.save(job);
                }
            } else {
                Map<String, Object> old = objectMapper.readValue(oldJson, Map.class);
                switch (targetType) {
                    case JOB_SEEKER -> {
                        UUID userId = action.getTargetId();
                        JobSeeker jobSeeker = jobSeekerRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND));
                        Optional.ofNullable(old.get("fullName")).ifPresent(v -> jobSeeker.setFullName(v.toString()));
                        Optional.ofNullable(old.get("bio")).ifPresent(v -> jobSeeker.setBio((String) v));
                        Optional.ofNullable(old.get("skill")).ifPresent(v -> jobSeeker.setSkill((String) v));
                        Optional.ofNullable(old.get("language")).ifPresent(v -> jobSeeker.setLanguage((String) v));
                        Optional.ofNullable(old.get("yearExperience")).ifPresent(v -> jobSeeker.setYearExperience((Integer) v));
                        jobSeekerRepository.save(jobSeeker);
                    }
                    case RECRUITER -> {
                        UUID userId = action.getTargetId();
                        recruiterRepository.findById(userId).ifPresent(r -> {
                            Optional.ofNullable(old.get("companyName")).ifPresent(v -> r.setCompanyName((String) v));
                            Optional.ofNullable(old.get("description")).ifPresent(v -> r.setDescription((String) v));
                            recruiterRepository.save(r);
                        });
                    }
                    case JOB -> {
                        UUID jobId = action.getTargetId();
                        jobRepository.findById(jobId).ifPresent(job -> {
                            Optional.ofNullable(old.get("title")).ifPresent(v -> job.setTitle((String) v));
                            Optional.ofNullable(old.get("description")).ifPresent(v -> job.setDescription((String) v));
                            Optional.ofNullable(old.get("salaryMin")).ifPresent(v -> job.setSalaryMin((double) v));
                            Optional.ofNullable(old.get("salaryMax")).ifPresent(v -> job.setSalaryMax((double) v));
                            Optional.ofNullable(old.get("yearExperienceRequired")).ifPresent(v -> job.setYearExperienceRequired((Integer) v));
                            jobRepository.save(job);
                        });
                    }
                    default -> throw new AppException(ErrorCode.REPORT_TYPE_NOT_FOUND);
                }
            }
            UserAction restore = UserAction.builder()
                    .targetId(action.getTargetId())
                    .targetType(action.getTargetType())
                    .actionType(action.getActionType())
                    .reason(reason)
                    .oldData(null)
                    .build();
            userActionRepository.save(restore);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
