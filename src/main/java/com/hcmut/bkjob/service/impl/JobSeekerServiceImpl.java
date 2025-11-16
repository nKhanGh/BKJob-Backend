package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.Job;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobSeekerMapper;
import com.hcmut.bkjob.mapper.PageMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.repository.JobViewRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.*;
import com.nimbusds.jose.JOSEException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobSeekerServiceImpl implements JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JobSeekerMapper jobSeekerMapper;
    private final S3Service s3Service;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JwtService jwtService;
    private final PageMapper pageMapper;
    private final JobRepository jobRepository;
    private final UserService userService;
    private final JobViewRepository jobViewRepository;
    private final UserActionService userActionService;

    @Override
    public UserCreationResponse create(JobSeekerRequest request) throws JOSEException {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if(user.getStatus().equals(UserStatus.ACTIVE)) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        if(!user.getStatus().equals(UserStatus.VERIFIED))
            throw new AppException(ErrorCode.USER_NOT_VERIFIED);

        user.setType(UserType.JOB_SEEKER);
        user.setStatus(UserStatus.ACTIVE);

        JobSeeker jobSeeker = JobSeeker.builder()
                .user(user)
                .fullName(request.getFullName())
                .gender(request.getGender())
                .bio(request.getBio())
                .dob(request.getDob())
                .experience(request.getExperience())
                .yearExperience(request.getYearExperience())
                .jobStatus(request.getJobStatus())
                .skill(request.getSkill())
                .language(request.getLanguage())
                .build();
        jobSeekerRepository.save(jobSeeker);
        user.setJobSeeker(jobSeeker);
        User savedUser = userRepository.save(user);
//        kafkaService.sendWelcomeToApplication(savedUser.getEmail());
        kafkaTemplate.send("welcome-to-application", savedUser.getEmail());
        String accessToken = jwtService.generateToken(savedUser, true);
        String refreshToken = jwtService.generateToken(savedUser, false);
        return UserCreationResponse.builder()
                .userResponse(userMapper.toResponse(savedUser))
                .refreshToken(refreshToken)
                .accessToken(accessToken)
                .build();
    }

    @Override
    @Transactional
    public UserResponse update(
            UUID userId,
            JobSeekerUpdateRequest request,
            MultipartFile cv,
            MultipartFile avatar,
            boolean adminResetAvatar
    ) throws IOException {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String actorEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        String role = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst().orElse("");

        boolean isAdmin = role.equals("ADMIN");
        boolean isOwner = actorEmail.equals(user.getEmail());
        if (!isAdmin && !isOwner)
            throw new AppException(ErrorCode.UNAUTHORIZATION);

        JobSeeker jobSeeker = user.getJobSeeker();
        if (jobSeeker == null)
            throw new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND);

        // ========= Snapshot oldData chỉ khi admin update =========
        Map<String, Object> old = null;
        if (isAdmin) {
            old = Map.of(
                    "fullName", jobSeeker.getFullName(),
                    "bio", jobSeeker.getBio(),
                    "skill", jobSeeker.getSkill(),
                    "language", jobSeeker.getLanguage(),
                    "yearExperience", jobSeeker.getYearExperience(),
                    "avatarUrl", user.getAvatarUrl()
            );
        }

        // ========= USER UPDATE LOGIC =========
        if (isOwner) {

            if (cv != null) {
                String cvUrl = s3Service.uploadFile(cv, FolderName.bkjobCv);
                if (jobSeeker.getCv() != null)
                    s3Service.deleteFile(jobSeeker.getCv());
                jobSeeker.setCv(cvUrl);
            }

            if (avatar != null) {
                String avatarUrl = s3Service.uploadFile(avatar, FolderName.bkjobImage);
                s3Service.deleteFile(user.getAvatarUrl());
                user.setAvatarUrl(avatarUrl);
            }

            jobSeekerMapper.updateJobSeeker(request, jobSeeker);
        }

        // ========= ADMIN UPDATE LOGIC =========
        if (isAdmin) {

            // Admin chỉ cho sửa các field public
            if (request.getFullName() != null)
                jobSeeker.setFullName(request.getFullName());

            if (request.getBio() != null)
                jobSeeker.setBio(request.getBio());

            if (request.getSkill() != null)
                jobSeeker.setSkill(request.getSkill());

            if (request.getLanguage() != null)
                jobSeeker.setLanguage(request.getLanguage());


            jobSeeker.setYearExperience(request.getYearExperience());

            // ADMIN RESET AVATAR
            if (adminResetAvatar) {
                s3Service.deleteFile(user.getAvatarUrl());
                user.setAvatarUrl("https://bkjobfile.s3.ap-southeast-2.amazonaws.com/bkjobImage/default_avatar.jpg");
            }

            // ======= GHI LOG (oldData + reason) =======
            User admin = userRepository.findByEmail(actorEmail).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
            userActionService.logAction(
                    admin.getId(),
                    userId,
                    ReportType.JOB_SEEKER,
                    AdminActionType.UPDATE,
                    request.getReason(),                       // Admin reason
                    new ObjectMapper().writeValueAsString(old) // oldData
            );
        }

        jobSeekerRepository.save(jobSeeker);
        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    @Override
    public PageResponse<UserResponse> getRecommendationJobSeekers(int page, int size) {
        UserResponse currentUser = userService.getMyInfo();

        // Lấy tất cả jobSeekers và jobs để tính điểm
        List<JobSeeker> allJobSeekers = jobSeekerRepository.findAll();
        List<Job> allJobs = jobRepository.findByRecruiter_UserId(currentUser.getId());

        // Tính điểm nổi bật cho từng JobSeeker
        List<JobSeekerScore> scoredSeekers = allJobSeekers.stream()
                .map(js -> new JobSeekerScore(js, computeHighlightScore(js, allJobs)))
                .sorted(Comparator.comparingDouble(JobSeekerScore::score).reversed())
                .toList();

        // Áp dụng phân trang thủ công
        int start = page * size;
        int end = Math.min(start + size, scoredSeekers.size());
        List<JobSeekerScore> pageContent = scoredSeekers.subList(start, end);

        // Map sang UserResponse
        List<UserResponse> userResponses = pageContent.stream()
                .map(item -> userMapper.toResponse(item.jobSeeker().getUser()))
                .toList();

        return pageMapper.toPageResponse(userResponses, page, size, scoredSeekers.size());
    }

    private record JobSeekerScore(JobSeeker jobSeeker, double score) {}

    private double computeHighlightScore(JobSeeker js, List<Job> allJobs) {
        double score = 0;

        score += recruiterViewScore(js, allJobs) * 0.25;
        score += experienceScore(js) * 0.25;
        score += skillDemandScore(js, allJobs) * 0.3;
        score += (js.getCv() != null ? 1.0 : 0.0) * 0.1;

        if (js.getUser() != null && js.getUser().getUpdatedAt() != null) {
            score += recencyScore(js.getUser().getUpdatedAt()) * 0.1;
        }

        return score;
    }

    private double recruiterViewScore(JobSeeker js, List<Job> recruiterJobs) {
        // Lấy danh sách jobId của recruiter hiện tại
        List<UUID> recruiterJobIds = recruiterJobs.stream()
                .map(Job::getId)
                .toList();

        if (recruiterJobIds.isEmpty()) return 0;

        // Đếm số lần jobSeeker này đã xem job của recruiter
        long views = jobViewRepository.countByUserIdAndJobIdIn(js.getUserId(), recruiterJobIds);

        // Chuẩn hóa về [0,1] (ví dụ: 5 lượt xem = max điểm)
        return Math.min(1.0, views / 10.0);
    }

    private double experienceScore(JobSeeker js) {
        int y = js.getYearExperience();
        if (y >= 10) return 1.0;
        if (y >= 7) return 0.8;
        if (y >= 5) return 0.6;
        if (y >= 3) return 0.4;
        return 0.2;
    }

    private double skillDemandScore(JobSeeker js, List<Job> allJobs) {
        if (js.getSkill() == null) return 0;

        var skills = Arrays.stream(js.getSkill().toLowerCase().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        long total = allJobs.size();
        if (total == 0) return 0;

        long matched = allJobs.stream()
                .filter(j -> j.getSkillRequired() != null &&
                        skills.stream().anyMatch(s -> j.getSkillRequired().stream().map(String::toLowerCase).toList().contains(s)))
                .count();

        return (double) matched / total;
    }

    private double recencyScore(Instant updatedAt) {
        long days = ChronoUnit.DAYS.between(updatedAt, Instant.now());
        if (days <= 7) return 1.0;
        if (days <= 30) return 0.8;
        if (days <= 90) return 0.5;
        return 0.2;
    }

}
