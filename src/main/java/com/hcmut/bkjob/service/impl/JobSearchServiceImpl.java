package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.request.JobSearchRequest;
import com.hcmut.bkjob.entity.JobSearch;
import com.hcmut.bkjob.repository.JobSearchRepository;
import com.hcmut.bkjob.service.JobSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobSearchServiceImpl implements JobSearchService {

    private final JobSearchRepository jobSearchRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void logSearch(UUID userId, JobSearchRequest searchRequest) {
        try {
            String filtersJson = objectMapper.writeValueAsString(searchRequest);
            JobSearch jobSearch = JobSearch.builder()
                    .userId(userId)
                    .keyword(searchRequest.getKeyword()) // có thể trích xuất từ searchRequest
                    .filters(filtersJson)
                    .build();
            jobSearchRepository.save(jobSearch);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}