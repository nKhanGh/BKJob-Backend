package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.request.UserActionRequest;
import com.hcmut.bkjob.dto.response.AdminActionDashboardResponse;
import com.hcmut.bkjob.dto.response.UserActionResponse;
import com.hcmut.bkjob.enums.UserActionType;
import com.hcmut.bkjob.enums.ReportType;

import java.util.List;
import java.util.UUID;

public interface UserActionService {
    UserActionResponse create(AdminActionRequest request);
    UserActionResponse getById(UUID id);
    List<UserActionResponse> getAll();
    AdminActionDashboardResponse getAdminActionsFiltered(AdminActionFilterRequest filter, int page, int size);
    UserActionResponse logAction(UserActionRequest request);
    void rollbackAction(UUID actionId, String reason);
}
