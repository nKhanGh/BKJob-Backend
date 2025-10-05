package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.request.JobSeekerUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.FolderName;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.JobSeekerMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.JobSeekerService;
import com.hcmut.bkjob.service.JwtService;
import com.hcmut.bkjob.service.S3Service;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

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
    public UserResponse update(UUID userId, JobSeekerUpdateRequest request, MultipartFile cv, MultipartFile avatar) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String emailRequest =  SecurityContextHolder.getContext().getAuthentication().getName();
        if(!emailRequest.equals(user.getEmail()))
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        JobSeeker jobSeeker = user.getJobSeeker();
        if(jobSeeker == null)
            throw new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND);
        String avatarUrl;
        String cvUrl;
        if(cv != null){
            cvUrl = s3Service.uploadFile(cv, FolderName.bkjobCv);
            if(jobSeeker.getCv() != null)
                s3Service.deleteFile(jobSeeker.getCv());
            jobSeeker.setCv(cvUrl);
        }
        if(avatar != null){
            avatarUrl = s3Service.uploadFile(avatar, FolderName.bkjobImage);
            s3Service.deleteFile(user.getAvatarUrl());
            user.setAvatarUrl(avatarUrl);
        }
        jobSeekerMapper.updateJobSeeker(request, jobSeeker);
        jobSeeker.setUser(user);
        user.setJobSeeker(jobSeeker);
        jobSeekerRepository.save(jobSeeker);
        userRepository.save(user);
        return userMapper.toResponse(user);
    }
}