package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String email;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    private UserType type;     // "JOB_SEEKER" hoặc "RECRUITER"

    @Enumerated(EnumType.STRING)
    private UserStatus status;   // ACTIVE, INACTIVE
}