package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.JobSeekerStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "job_seekers")
public class JobSeeker {
    @Id
    private UUID id; // cùng id với User

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    private String gender;
    private String bio;
    private LocalDate dob;
    private String experience;

    @Enumerated(EnumType.STRING)
    private JobSeekerStatus jobStatus;
    private String skill;
    private String language;
    private String cv; // link tới file CV
}