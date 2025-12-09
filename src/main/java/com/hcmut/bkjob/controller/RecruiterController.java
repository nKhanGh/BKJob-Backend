package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.service.RecruiterService;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/recruiters")
@RequiredArgsConstructor
public class RecruiterController {

    private final RecruiterService recruiterService;

    @PostMapping
    public ApiResponse<UserCreationResponse> create(@RequestBody RecruiterRequest request) throws JOSEException {
        return ApiResponse.<UserCreationResponse>builder()
                .result(recruiterService.create(request))
                .build();
    }

    @PutMapping("/{userId}")
    ApiResponse<UserResponse> update(
            @PathVariable UUID userId,
            @RequestPart(required = false, value = "avatar")MultipartFile avatar,
            @RequestPart("data")RecruiterUpdateRequest request,
            @RequestPart(value = "adminResetAvatar", required = false) boolean adminResetAvatar
            ) throws IOException {
        return ApiResponse.<UserResponse>builder()
                .result(recruiterService.update(userId, request, avatar,  adminResetAvatar))
                .build();
    }

    @GetMapping("ranking/application")
    ApiResponse<PageResponse<UserResponse>> getCompanyRankingByApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size
            ){
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .result(recruiterService.rankingCompanyByApplication(page, size))
                .build();
    }
}