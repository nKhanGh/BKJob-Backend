package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;
import com.hcmut.bkjob.service.IndustryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/industries")
@RequiredArgsConstructor
public class IndustryController {

    private final IndustryService industryService;

    @GetMapping("/all")
    public ApiResponse<List<IndustryResponse>> getAllIndustries(){
        return ApiResponse.<List<IndustryResponse>>builder()
                .result(industryService.getAllIndustries())
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<IndustryResponse>> getIndustries(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<IndustryResponse>>builder()
                .result(industryService.getIndustries(page, size))
                .build();
    }

    @PostMapping
    public ApiResponse<IndustryResponse> createIndustry(@RequestBody IndustryRequest request) {
        return ApiResponse.<IndustryResponse>builder()
                .result(industryService.createIndustry(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<IndustryResponse> updateIndustry(
            @PathVariable UUID id,
            @RequestBody IndustryRequest request) {
        return ApiResponse.<IndustryResponse>builder()
                .result(industryService.updateIndustry(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public void deleteIndustry(@PathVariable UUID id) {
        industryService.deleteIndustry(id);
    }

    @PostMapping("/create-list")
    public ApiResponse<List<IndustryResponse>> createIndustries(@RequestBody List<IndustryRequest> industries) {
        return ApiResponse.<List<IndustryResponse>>builder()
                .result(industryService.createIndustries(industries))
                .build();
    }
}