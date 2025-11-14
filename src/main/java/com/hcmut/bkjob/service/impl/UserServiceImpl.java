package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.UserRepository;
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
    public void deleteUser(UUID userId) {
        UserResponse actionUser = getMyInfo();
        if(actionUser.getType() != UserType.ADMIN || actionUser.getId() != userId)
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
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
