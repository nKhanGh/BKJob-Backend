package com.hcmut.bkjob.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "job_search")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobSearch extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID userId;        // có thể null nếu guest

    private String keyword;

    @Column(columnDefinition = "TEXT")
    private String filters;     // JSON string lưu lại toàn bộ JobSearchRequest
}