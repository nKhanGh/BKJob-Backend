package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IndustryMapper {
    private final JobRepository jobRepository;

    public IndustryResponse toResponse(Industry industry) {
        return IndustryResponse.builder()
                .id(industry.getId())
                .name(industry.getName())
                .description(industry.getDescription())
                .iconUrl(industry.getIconUrl())
                .isActive(industry.isActive())
                .jobCount(jobRepository.countByIndustryId(industry.getId()))
                .icon(industry.getIcon())
                .build();
    }

    public Industry toEntity(IndustryRequest request) {
        return Industry.builder()
                .name(request.getName())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .isActive(request.isActive())
                .icon(request.getIcon())
                .build();
    }
}
