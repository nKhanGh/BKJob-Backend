package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.Experience;
import com.hcmut.bkjob.enums.JobStatus;
import com.hcmut.bkjob.enums.JobType;
import com.hcmut.bkjob.enums.WorkLocation;
import com.hcmut.bkjob.utils.StringListConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class   Job extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;
    private String description;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "LONGTEXT")
    private List<String> requirements;

    private String benefits;

    private Double salaryMin;
    private Double salaryMax;

    @Enumerated(EnumType.STRING)
    private JobType jobType;

    @Enumerated(EnumType.STRING)
    private WorkLocation workLocation;

    @Enumerated(EnumType.STRING)
    private Experience experienceRequired;
    private int yearExperienceRequired;

    private String educationRequired;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "LONGTEXT")
    private List<String> skillRequired;

    @Enumerated(EnumType.STRING)
    private JobStatus status; // OPEN, CLOSED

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

    @ManyToOne
    @JoinColumn(name = "address_id") // FK trỏ về Address
    private Address address;
}