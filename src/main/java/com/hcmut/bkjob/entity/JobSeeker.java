package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobSeekerStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "job_seekers")
public class JobSeeker extends BaseEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId; // cùng id với User

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    private String fullName;
    private String gender;
    private String bio;
    private LocalDate dob;
    @Enumerated(EnumType.STRING)
    private Experience experience;
    private int yearExperience;

    @Enumerated(EnumType.STRING)
    private JobSeekerStatus jobStatus;
    private List<String> skills;
    private List<String> languages;
    private String cv; // link tới file CV
}