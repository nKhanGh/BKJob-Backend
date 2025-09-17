package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;

import java.util.List;
import java.util.UUID;

public interface IndustryService {
    List<IndustryResponse> getAllIndustries();

    IndustryResponse createIndustry(IndustryRequest request);

    IndustryResponse updateIndustry(UUID id, IndustryRequest request);

    void deleteIndustry(UUID id);
}
