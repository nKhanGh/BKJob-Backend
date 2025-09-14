package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.enums.JobType;
import com.hcmut.bkjob.enums.WorkLocation;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String requirements;
    private String benefits;

    private Double salaryMin;
    private Double salaryMax;

    @Enumerated(EnumType.STRING)
    private JobType jobType;

    @Enumerated(EnumType.STRING)
    private WorkLocation workLocation;
    private String educationRequired;

    @Enumerated(EnumType.STRING)
    private Experience experienceRequire;
    private String skillRequired;

    @Enumerated(EnumType.STRING)
    private JobStatus status; // OPEN, CLOSED

    private Integer applicationCount;
    private Integer viewCount;
    private LocalDate applicationDeadline;

    @ManyToOne
    @JoinColumn(name = "recruiter_id")
    private Recruiter recruiter;

    @ManyToOne
    @JoinColumn(name = "industry_id")
    private Industry industry;

    @OneToMany(mappedBy = "job")
    private List<Application> applications;

    @OneToMany(mappedBy = "job")
    private List<SavedJob> savedJobs;
}