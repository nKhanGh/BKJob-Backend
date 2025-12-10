package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.IndustryMapper;
import com.hcmut.bkjob.repository.IndustryRepository;
import com.hcmut.bkjob.service.IndustryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IndustryServiceImpl implements IndustryService {

    private final IndustryRepository industryRepository;
    private final IndustryMapper industryMapper;

    @Override
    public List<IndustryResponse> getAllIndustries() {
        return industryRepository.findAll().stream().map(industryMapper::toResponse)
                .toList();
    }

    @Override
    public PageResponse<IndustryResponse> getIndustries(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Industry> industryPage = industryRepository.findAll(pageable);

        return PageResponse.<IndustryResponse>builder()
                .size(industryPage.getSize())
                .totalElements(industryPage.getTotalElements())
                .page(page)
                .items(industryPage.getContent().stream().map(industryMapper::toResponse).toList())
                .totalPages(industryPage.getTotalPages())
                .build();
    }

    @Override
    public IndustryResponse createIndustry(IndustryRequest request) {
        Industry industry = industryMapper.toEntity(request);
        industry.setActive(true);
        return industryMapper.toResponse(industryRepository.save(industry));
    }

    @Override
    public IndustryResponse updateIndustry(UUID id, IndustryRequest request) {
        Industry industry = industryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_FOUND));

        industry.setName(request.getName());
        industry.setDescription(request.getDescription());
        industry.setIconUrl(request.getIconUrl());
        industry.setActive(true);

        return industryMapper.toResponse(industryRepository.save(industry));
    }

    @Override
    public void deleteIndustry(UUID id) {
        industryRepository.deleteById(id);
    }
    @Override
    public List<IndustryResponse> createIndustries(List<IndustryRequest> industries) {
        return industries.stream().map(this::createIndustry).toList();
    }
}