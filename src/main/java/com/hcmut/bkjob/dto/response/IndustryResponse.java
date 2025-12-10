package com.hcmut.bkjob.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class IndustryResponse {
    private UUID id;
    private String name;
    private String description;
    private String iconUrl;
    private boolean isActive;
    private int jobCount;
    private String icon;
}