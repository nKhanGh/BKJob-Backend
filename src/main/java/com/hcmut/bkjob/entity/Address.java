package com.hcmut.bkjob.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String district; // huyện
    private String province; // tỉnh

    @OneToMany(mappedBy = "address")
    private List<Job> jobs; // 1 address có nhiều job

    @OneToMany(mappedBy = "address")
    private List<Recruiter> recruiters; // 1 address có nhiều job
}