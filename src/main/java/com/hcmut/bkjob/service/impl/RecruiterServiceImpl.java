package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.Address;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.RecruiterMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.AddressRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.UserActionService;
import com.hcmut.bkjob.service.JwtService;
import com.hcmut.bkjob.service.RecruiterService;
import com.hcmut.bkjob.service.S3Service;
import com.nimbusds.jose.JOSEException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecruiterServiceImpl implements RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final S3Service s3Service;
    private final RecruiterMapper recruiterMapper;
    private final AddressRepository addressRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JwtService jwtService;
    private final UserActionService userActionService;

    @Override
    public UserCreationResponse create(RecruiterRequest request) throws JOSEException {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if(!user.getStatus().equals(UserStatus.VERIFIED))
            throw new AppException(ErrorCode.USER_NOT_VERIFIED);
        Address address = addressRepository.findById(request.getAddressId())
                        .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
        user.setType(UserType.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);
        user.setAvatarUrl("https://cdn-new.topcv.vn/unsafe/https://static.topcv.vn/v4/image/normal-company/logo_default.png");

        Recruiter recruiter = Recruiter.builder()
                .user(user) // gắn user
                .companyName(request.getCompanyName())
                .address(address)
                .description(request.getDescription())
                .build();

        user.setRecruiter(recruiter);
        User savedUser = userRepository.save(user);

//        kafkaService.sendWelcomeToApplication(savedUser.getEmail());
        kafkaTemplate.send("welcome-to-application", savedUser.getEmail());
        String accessToken = jwtService.generateToken(savedUser, true);
        String refreshToken = jwtService.generateToken(savedUser, false);
        return UserCreationResponse.builder()
                .userResponse(userMapper.toResponse(savedUser))
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    @Transactional
    public UserResponse update(
            UUID userId,
            RecruiterUpdateRequest request,
            MultipartFile avatar,
            boolean adminResetAvatar
    ) throws IOException {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String actorEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        String role = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst().orElse("");

        boolean isAdmin = role.equals("ADMIN");
        boolean isOwner = actorEmail.equals(user.getEmail());

        if (!isAdmin && !isOwner)
            throw new AppException(ErrorCode.UNAUTHORIZATION);

        Recruiter recruiter = user.getRecruiter();
        if (recruiter == null)
            throw new AppException(ErrorCode.RECRUITER_NOT_FOUND);

        // ========= 1. Snapshot oldData khi admin update =========
        Map<String, Object> old = null;
        if (isAdmin) {
            old = Map.of(
                    "companyName", recruiter.getCompanyName(),
                    "description", recruiter.getDescription(),
                    "addressId", recruiter.getAddress() != null ? recruiter.getAddress().getId() : null,
                    "avatarUrl", user.getAvatarUrl()
            );
        }

        // ========= 2. USER UPDATE LOGIC =========
        if (isOwner) {
            if (avatar != null) {
                String avatarUrl = s3Service.uploadFile(avatar, FolderName.bkjobImage);
                s3Service.deleteFile(user.getAvatarUrl());
                user.setAvatarUrl(avatarUrl);
            }

            // cho phép owner tự sửa thông tin công ty của mình
            if (request.getCompanyName() != null)
                recruiter.setCompanyName(request.getCompanyName());

            if (request.getDescription() != null)
                recruiter.setDescription(request.getDescription());

            if (request.getAddressId() != null) {
                Address address = addressRepository.findById(request.getAddressId())
                        .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
                recruiter.setAddress(address);
            }
        }

        // ========= 3. ADMIN UPDATE LOGIC =========
        if (isAdmin) {

            if (request.getCompanyName() != null)
                recruiter.setCompanyName(request.getCompanyName());

            if (request.getDescription() != null)
                recruiter.setDescription(request.getDescription());

            if (request.getAddressId() != null) {
                Address address = addressRepository.findById(request.getAddressId())
                        .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
                recruiter.setAddress(address);
            }

            // === RESET AVATAR về default ===
            if (adminResetAvatar) {
                s3Service.deleteFile(user.getAvatarUrl());
                user.setAvatarUrl("https://cdn-new.topcv.vn/unsafe/https://static.topcv.vn/v4/image/normal-company/logo_default.png");
            }

            // === LOG ADMIN ACTION ===
            User admin = userRepository.findByEmail(actorEmail)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

            userActionService.logAction(
                    admin.getId(),
                    userId,
                    ReportType.RECRUITER,
                    AdminActionType.UPDATE,
                    request.getReason(),
                    new ObjectMapper().writeValueAsString(old)
            );
        }

        recruiterRepository.save(recruiter);
        userRepository.save(user);

        return userMapper.toResponse(user);
    }

}