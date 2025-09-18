package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.JobSeekerRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.JobSeeker;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.JobSeekerRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.JobSeekerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobSeekerServiceImpl implements JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse create(JobSeekerRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        user.setType(UserType.JOB_SEEKER);
        user.setStatus(UserStatus.ACTIVE);

        JobSeeker jobSeeker = JobSeeker.builder()
                .user(user)
                .fullName(request.getFullName())
                .gender(request.getGender())
                .bio(request.getBio())
                .dob(request.getDob())
                .experience(request.getExperience())
                .jobStatus(request.getJobStatus())
                .skill(request.getSkill())
                .language(request.getLanguage())
                .build();

        user.setJobSeeker(jobSeeker);
        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }
}