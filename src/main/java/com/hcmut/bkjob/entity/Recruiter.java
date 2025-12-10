package com.hcmut.bkjob.entity;

import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "recruiters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recruiter extends BaseEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    private String companyName; // Tên công ty

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "recruiter")
    private List<Job> jobs;

    @ManyToOne
    @JoinColumn(name = "address_id") // FK trỏ về Address
    private Address address;

    String employeesSize;

    @ManyToMany
    @JoinTable(
            name = "recruiter_industries",
            joinColumns = @JoinColumn(name = "recruiter_id"),
            inverseJoinColumns = @JoinColumn(name = "industry_id")
    )
    private List<Industry> industries;


}