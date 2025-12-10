package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;

import java.util.List;
import java.util.UUID;

public interface IndustryService {
    PageResponse<IndustryResponse> getIndustries(int page, int size);
    List<IndustryResponse> getAllIndustries();

    IndustryResponse createIndustry(IndustryRequest request);
    List<IndustryResponse> createIndustries(List<IndustryRequest> industries);

    IndustryResponse updateIndustry(UUID id, IndustryRequest request);

    void deleteIndustry(UUID id);
}
