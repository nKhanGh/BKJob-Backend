package com.hcmut.bkjob.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterRequest {
    private UUID userId;
    private String name;
    private String address;
    private String description;
}