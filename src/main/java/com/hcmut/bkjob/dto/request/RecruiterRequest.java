package com.hcmut.bkjob.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterRequest {
    private UUID userId;
    private UUID addressId;
    private String companyName;
    private String description;
    private String employeesSize;
    private List<UUID> industryIds;
}