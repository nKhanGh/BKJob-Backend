package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.request.InactivateRequest;
import com.hcmut.bkjob.dto.response.AdminActionDashboardResponse;
import com.hcmut.bkjob.dto.response.UserActionResponse;
import com.hcmut.bkjob.service.UserActionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/user-action")
public class UserActionController {
    UserActionService userActionService;

    @PostMapping
    public ApiResponse<UserActionResponse> create(@RequestBody AdminActionRequest request) {
        return ApiResponse.<UserActionResponse>builder()
                .result(userActionService.create(request))
                .message("Create Admin Action Successfully!")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<UserActionResponse> getById(@PathVariable  UUID id) {
        return ApiResponse.<UserActionResponse>builder()
                .result(userActionService.getById(id))
                .message("Get Admin Action Successfully!")
                .build();
    }

    @GetMapping
    public ApiResponse<List<UserActionResponse>> getAll() {
        return ApiResponse.<List<UserActionResponse>>builder()
                .result(userActionService.getAll())
                .message("Get All Admin Action Successfully!")
                .build();
    }

    @GetMapping("/filter")
    public ApiResponse<AdminActionDashboardResponse> getFilteredActions(
            AdminActionFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<AdminActionDashboardResponse>builder()
                .result(userActionService.getAdminActionsFiltered(filter, page, size))
                .build();
    }

    @PostMapping("/restore/{actionId}")
    public ApiResponse<Void> restore(@PathVariable UUID actionId, @RequestBody InactivateRequest request) {
        userActionService.rollbackAction(actionId, request.getReason());
        return ApiResponse.<Void>builder()
                .message("Restore Admin Action Successfully!")
                .build();
    }
}
