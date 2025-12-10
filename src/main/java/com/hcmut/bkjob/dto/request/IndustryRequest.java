package com.hcmut.bkjob.dto.request;

import lombok.Data;

@Data
public class IndustryRequest {
    private String name;
    private String description;
    private String iconUrl;
    private boolean isActive;//Mặc định là true
    private String icon;
}