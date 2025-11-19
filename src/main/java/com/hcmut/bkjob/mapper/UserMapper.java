package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.response.RegisterResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {
    private final JobSeekerMapper jobSeekerMapper;
    private final RecruiterMapper recruiterMapper;

    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .type(user.getType())
                .status(user.getStatus())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .seekerResponse(jobSeekerMapper.toResponse(user.getJobSeeker()))
                .recruiterResponse(recruiterMapper.toResponse(user.getRecruiter()))
                .build();
    }

    public User toUser(RegisterRequest request){
        if(request == null) return null;
        return User.builder()
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }
}