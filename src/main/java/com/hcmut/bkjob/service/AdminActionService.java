package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.response.AdminActionResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

public interface AdminActionService {
    AdminActionResponse create(AdminActionRequest request);
    AdminActionResponse getById(UUID id);
    List<AdminActionResponse> getAll();
    PageResponse<AdminActionResponse> getAdminActionsFiltered(AdminActionFilterRequest filter, int page, int size);
}
