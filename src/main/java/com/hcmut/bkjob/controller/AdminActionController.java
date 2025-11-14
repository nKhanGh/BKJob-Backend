package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.response.AdminActionResponse;
import com.hcmut.bkjob.entity.AdminAction;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.service.AdminActionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/admin-action")
public class AdminActionController {
    AdminActionService adminActionService;

    @PostMapping
    public ApiResponse<AdminActionResponse> create(@RequestBody AdminActionRequest request) {
        return ApiResponse.<AdminActionResponse>builder()
                .result(adminActionService.create(request))
                .message("Create Admin Action Successfully!")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminActionResponse> getById(@PathVariable  UUID id) {
        return ApiResponse.<AdminActionResponse>builder()
                .result(adminActionService.getById(id))
                .message("Get Admin Action Successfully!")
                .build();
    }

    @GetMapping
    public ApiResponse<List<AdminActionResponse>> getAll() {
        return ApiResponse.<List<AdminActionResponse>>builder()
                .result(adminActionService.getAll())
                .message("Get All Admin Action Successfully!")
                .build();
    }

    @GetMapping("/filter")
    public ApiResponse<PageResponse<AdminActionResponse>> getFilteredActions(
            AdminActionFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<AdminActionResponse>>builder()
                .result(adminActionService.getAdminActionsFiltered(filter, page, size))
                .build();
    }
}
