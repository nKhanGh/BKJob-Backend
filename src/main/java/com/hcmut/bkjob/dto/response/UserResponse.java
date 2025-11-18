package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private UUID id;
    private String email;
    private String phoneNumber;
    private UserType type;
    private UserStatus status;
    private String avatarUrl;
    private Instant createdAt;

    private JobSeekerResponse seekerResponse; // Sẽ có thông tin nếu là Job seeker
    private RecruiterResponse recruiterResponse; // Sẽ có thông tin nếu là Recruiter
}