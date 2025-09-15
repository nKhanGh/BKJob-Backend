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
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String email;
    private String password;
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private UserType type;     // "JOB_SEEKER" hoặc "RECRUITER"

    @Enumerated(EnumType.STRING)
    private UserStatus status;   // ACTIVE, INACTIVE

    private String avatarUrl;

}