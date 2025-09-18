package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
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
            @PathVariable UUID jobId,
            @RequestParam UUID userId) {
        return ApiResponse.<Map<String, Boolean>>builder()
                .result(savedJobService.toggleSavedJob(userId, jobId))
                .build();
    }

    @GetMapping
    public ApiResponse<List<SavedJobResponse>> getSavedJobsByUser() {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<List<SavedJobResponse>>builder()
                .result(savedJobService.getSavedJobsByUser(userId))
                .build();
    }
}