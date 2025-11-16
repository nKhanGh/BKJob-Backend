package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.AdminActionType;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.UserActionService;
import com.hcmut.bkjob.service.UserService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserServiceImpl implements UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    UserActionService userActionService;
    @Override
    public UserResponse createUser(RegisterRequest request, UserStatus status) {
        var user = userRepository.findByEmail(request.getEmail());
        UserResponse userResponse = null;
        if(user.isPresent()){
            if(user.get().getStatus() == UserStatus.ACTIVE || user.get().getStatus() == UserStatus.INACTIVE){
                throw new AppException(ErrorCode.USER_EXISTED);
            }
            else {
                String password = request.getPassword();
                if(password != null) {
                    String encodePassword = passwordEncoder.encode(request.getPassword());
                    user.get().setPassword(encodePassword);
                }
                user.get().setPhoneNumber(request.getPhoneNumber());
                userResponse = userMapper.toResponse(userRepository.save(user.get()));
            }
        }
        else {
            User newUser = userMapper.toUser(request);
            String password = request.getPassword();
            if (password != null){
                String encodePassword = passwordEncoder.encode(password);
                newUser.setPassword(encodePassword);
            }
            newUser.setStatus(status);
            newUser.setAvatarUrl("https://bkjobfile.s3.ap-southeast-2.amazonaws.com/bkjobImage/default_avatar.jpg");
            userResponse = userMapper.toResponse(userRepository.save(newUser));
        }
        return userResponse;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public UserResponse getMyInfo() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUserPendingScheduler() {
        userRepository.deleteByStatusAndCreatedAtBefore(UserStatus.PENDING,
                Instant.now().minus(7, ChronoUnit.DAYS));
    }

    @Override
    public void resetPassword(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        log.info(password);
        String encodePassword = passwordEncoder.encode(password);
        user.setPassword(encodePassword);
        userRepository.save(user);
    }

    @Override
    public void setStatus(String email, UserStatus status) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setStatus(status);
        userRepository.save(user);
    }

    @Override
    public void inactiveUser(UUID userId, String reason) {
        UserResponse actionUser = getMyInfo();
        boolean isAdmin = actionUser.getType().equals(UserType.ADMIN);
        boolean isOwner = actionUser.getId().equals(userId);
        if(!isAdmin && !isOwner)
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        ReportType targetType = getTargetType(user);
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);

        if (isAdmin) {
            userActionService.logAction(
                    actionUser.getId(),
                    userId,
                    targetType,
                    AdminActionType.DELETE,
                    reason,
                    null
            );
        }
    }

    private static ReportType getTargetType(User user) {
        ReportType targetType;
        if (user.getType() == UserType.JOB_SEEKER) {
            if (user.getJobSeeker() == null)
                throw new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND);
            targetType = ReportType.JOB_SEEKER;
        }
        else if (user.getType() == UserType.RECRUITER) {
            if (user.getRecruiter() == null)
                throw new AppException(ErrorCode.RECRUITER_NOT_FOUND);
            targetType = ReportType.RECRUITER;
        }
        else {
            throw new AppException(ErrorCode.REPORT_TYPE_NOT_FOUND);
        }
        return targetType;
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public void restoreUser(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    public UserResponse getUserById(UUID userId) {
        User user =  userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }
}
