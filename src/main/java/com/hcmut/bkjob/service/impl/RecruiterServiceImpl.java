package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.RecruiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecruiterServiceImpl implements RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse create(RecruiterRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        user.setType(UserType.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);

        Recruiter recruiter = Recruiter.builder()
                .user(user) // gắn user
                .name(request.getName())
                .address(request.getAddress())
                .description(request.getDescription())
                .build();

        user.setRecruiter(recruiter);
        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }
}