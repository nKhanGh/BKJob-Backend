package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.response.SavedJobResponse;
import com.hcmut.bkjob.service.SavedJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/saved-jobs")
@RequiredArgsConstructor
public class SavedJobController {
    private final SavedJobService savedJobService;

    @PostMapping("/{jobId}/toggle")
    public ResponseEntity<Map<String, Boolean>> toggleSavedJob(
            @PathVariable UUID jobId,
            @RequestParam UUID userId) {
        return ResponseEntity.ok(savedJobService.toggleSavedJob(userId, jobId));
    }

    @GetMapping
    public ResponseEntity<List<SavedJobResponse>> getSavedJobs(
            @RequestParam UUID userId) {
        return ResponseEntity.ok(savedJobService.getSavedJobs(userId));
    }
}