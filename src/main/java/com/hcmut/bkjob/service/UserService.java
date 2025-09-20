package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.User;

import java.util.Optional;

public interface UserService {
    UserResponse createUser(RegisterRequest request);
    Optional<User> findByEmail(String email);
    UserResponse getMyInfo();
    void deleteUserPendingScheduler();
    void resetPassword(String email, String password);
}
