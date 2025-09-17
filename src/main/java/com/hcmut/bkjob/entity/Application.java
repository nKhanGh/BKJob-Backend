package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "applies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String coverLetter;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status; // pending, accepted, rejected

    private Double salaryExpect;

    private String cv; // link CV ứng viên dùng để nộp, có thể khác với cv trong JobSeeker

    @ManyToOne
    @JoinColumn(name = "job_seeker_id")
    private JobSeeker jobSeeker;

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;
}