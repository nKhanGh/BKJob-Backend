package com.hcmut.bkjob.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.request.UserActionRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.Address;
import com.hcmut.bkjob.entity.Industry;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.*;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.RecruiterMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.AddressRepository;
import com.hcmut.bkjob.repository.IndustryRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.UserActionService;
import com.hcmut.bkjob.service.JwtService;
import com.hcmut.bkjob.service.RecruiterService;
import com.hcmut.bkjob.service.S3Service;
import com.nimbusds.jose.JOSEException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
    private final ObjectMapper objectMapper;
    private final IndustryRepository industryRepository;

    @Override
    public UserCreationResponse create(RecruiterRequest request) throws JOSEException {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if(!user.getStatus().equals(UserStatus.VERIFIED))
            throw new AppException(ErrorCode.USER_NOT_VERIFIED);
        Address address = addressRepository.findById(request.getAddressId())
                        .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
        List<Industry> industryList = List.of();
        if(request.getIndustryIds() != null || !request.getIndustryIds().isEmpty()) {
            industryList = industryRepository.findAllById(request.getIndustryIds());
        }
        user.setType(UserType.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);
        user.setAvatarUrl("https://bkjobfile.s3.ap-southeast-2.amazonaws.com/bkjobImage/default_company.png");

        Recruiter recruiter = Recruiter.builder()
                .user(user) // gắn user
                .companyName(request.getCompanyName())
                .address(address)
                .description(request.getDescription())
                .industries(industryList)
                .employeesSize(request.getEmployeesSize())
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
        User actor = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean isAdmin = actor.getType() == UserType.ADMIN;
        boolean isOwner = actorEmail.equals(user.getEmail());

        if (!isAdmin && !isOwner)
            throw new AppException(ErrorCode.UNAUTHORIZATION);

        Recruiter recruiter = user.getRecruiter();
        if (recruiter == null)
            throw new AppException(ErrorCode.RECRUITER_NOT_FOUND);

        // ===== snapshot oldData dưới dạng UserResponse =====
        UserResponse old = null;
        if (isAdmin) {
            old = userMapper.toResponse(user);
        }

        // ===== OWNER update avatar =====
        if (isOwner && avatar != null) {
            String newAvatar = s3Service.uploadFile(avatar, FolderName.bkjobImage);

            if (user.getAvatarUrl() != null && user.getAvatarUrl().contains("s3"))
                s3Service.deleteFile(user.getAvatarUrl());

            user.setAvatarUrl(newAvatar);
        }

        // ===== update recruiter fields =====
        if (request.getCompanyName() != null)
            recruiter.setCompanyName(request.getCompanyName());

        if (request.getDescription() != null)
            recruiter.setDescription(request.getDescription());

        if (request.getAddressId() != null) {
            Address address = addressRepository.findById(request.getAddressId())
                    .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
            recruiter.setAddress(address);
        }

        if (request.getEmployeesSize() != null){
            recruiter.setEmployeesSize(request.getEmployeesSize());
        }

        if (request.getIndustryIds() != null){
            List<Industry> industries = industryRepository.findAllById(request.getIndustryIds());
            recruiter.setIndustries(industries);
        }

        // ===== admin reset avatar =====
        if (isAdmin && adminResetAvatar) {
            s3Service.deleteFile(user.getAvatarUrl());
            user.setAvatarUrl("https://bkjobfile.s3.ap-southeast-2.amazonaws.com/bkjobImage/default_company.png");
        }

        userActionService.logAction(
                UserActionRequest.builder()
                        .actorId(actor.getId())
                        .targetId(userId)
                        .targetType(ReportType.RECRUITER)
                        .actorType(actor.getType())
                        .actionType(UserActionType.UPDATE)
                        .reason(request.getReason())
                        .oldData(objectMapper.writeValueAsString(old)) // lưu UserResponse
                        .build()
        );

        recruiterRepository.save(recruiter);
        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    @Override
    public PageResponse<UserResponse> rankingCompanyByApplication(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> pages = userRepository.rankingCompanyByApplications(pageable);
        return PageResponse.<UserResponse>builder()
                .totalPages(pages.getTotalPages())
                .totalElements(pages.getTotalElements())
                .items(pages.getContent().stream().map(userMapper::toResponse).toList())
                .size(pages.getSize())
                .page(page)
                .build();
    }
}