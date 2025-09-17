package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;
import com.hcmut.bkjob.entity.Industry;
import org.springframework.stereotype.Component;

@Component
public class IndustryMapper {
    public IndustryResponse toResponse(Industry industry) {
        return IndustryResponse.builder()
                .id(industry.getId())
                .name(industry.getName())
                .description(industry.getDescription())
                .iconUrl(industry.getIconUrl())
                .isActive(industry.isActive())
                .build();
    }

    public Industry toEntity(IndustryRequest request) {
        return Industry.builder()
                .name(request.getName())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .isActive(request.isActive())
                .build();
    }
}
