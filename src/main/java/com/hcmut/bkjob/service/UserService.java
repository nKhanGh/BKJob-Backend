package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.request.UserFilterRequest;
import com.hcmut.bkjob.dto.response.UserDashboardResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;

import java.util.Optional;
import java.util.UUID;

public interface UserService {
    UserResponse createUser(RegisterRequest request, UserStatus status);
    Optional<User> findByEmail(String email);
    UserResponse getMyInfo();
    void deleteUserPendingScheduler();
    void resetPassword(String email, String password);
    void setStatus(String email, UserStatus status);
    void inactiveUser(UUID userId, String reason);
    void restoreUser(UUID userId);
    UserResponse getUserById(UUID userId);
    UserDashboardResponse getFilterUser(UserFilterRequest request, int page, int size);
}
