package com.hcmut.bkjob.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "jobs")
public class JobDocument {
    @Id
    private UUID id;

    private String title;

    private String companyName;

    private String description;

    private Double salaryMin;

    private Double salaryMax;

    private String jobType;

    private String workLocation;

    private String experienceRequired;

    private String industryName;

    private LocalDate postedDate;

    private LocalDate applicationDeadline;
}