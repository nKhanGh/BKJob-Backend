package com.hcmut.bkjob.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "job_view")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobView extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID userId;    // có thể null nếu guest

    private UUID jobId;
}