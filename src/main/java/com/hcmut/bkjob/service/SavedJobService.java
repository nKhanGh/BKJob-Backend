package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.SavedJobResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SavedJobService {
    Map<String, Boolean> toggleSavedJob(UUID userId, UUID jobId);
    List<SavedJobResponse> getSavedJobsByUser(UUID userId);
}
