package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.SavedJobResponse;
import com.hcmut.bkjob.service.SavedJobService;
import com.hcmut.bkjob.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/saved-jobs")
@RequiredArgsConstructor
public class SavedJobController {
    private final SavedJobService savedJobService;
    private final UserService userService;

    @PostMapping("/{jobId}/toggle")
    public ApiResponse<Map<String, Boolean>> toggleSavedJob(
            @PathVariable UUID jobId) {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<Map<String, Boolean>>builder()
                .result(savedJobService.toggleSavedJob(userId, jobId))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<SavedJobResponse>> getSavedJobsByUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<PageResponse<SavedJobResponse>>builder()
                .result(savedJobService.getSavedJobsByUser(userId, page, size))
                .build();
    }
}