package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.ApplicationRequest;
import com.hcmut.bkjob.dto.response.ApplicationResponse;

import java.util.List;
import java.util.UUID;

public interface ApplicationService {
    ApplicationResponse create(ApplicationRequest request);
    ApplicationResponse update(UUID id, ApplicationRequest request);
    void delete(UUID id);
    ApplicationResponse getById(UUID id);
    List<ApplicationResponse> getAll();
}