package com.hcmut.bkjob.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "jobs")
public class JobDocument {
    @Id
    private String id;

    @Field(type = FieldType.Text, name = "title")
    private String title;

    @Field(type = FieldType.Text, name = "companyName")
    private String companyName;

    @Field(type = FieldType.Double, name = "salaryMin")
    private Double salaryMin;

    @Field(type = FieldType.Double, name = "salaryMax")
    private Double salaryMax;

    @Field(type = FieldType.Keyword, name = "jobType")
    private String jobType;

    @Field(type = FieldType.Keyword, name = "workLocation")
    private String workLocation;

    @Field(type = FieldType.Keyword, name = "experienceRequired")
    private String experienceRequired;

    @Field(type = FieldType.Keyword, name = "industryName")
    private String industryName;

    @Field(type = FieldType.Date, format = DateFormat.date_time, name = "postedDate")
    private Instant postedDate;

    @Field(type = FieldType.Keyword, name = "district")
    private String district;

    @Field(type = FieldType.Keyword, name = "province")
    private String province;

    @Field(type = FieldType.Keyword, name = "recruiterId")
    private String recruiterId;

    @Field(type = FieldType.Keyword, name = "status")
    private String status;
}