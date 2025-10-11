package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.RecruiterRequest;
import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.UserCreationResponse;
import com.hcmut.bkjob.dto.response.UserResponse;
import com.hcmut.bkjob.entity.Address;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.FolderName;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.RecruiterMapper;
import com.hcmut.bkjob.mapper.UserMapper;
import com.hcmut.bkjob.repository.AddressRepository;
import com.hcmut.bkjob.repository.RecruiterRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.JwtService;
import com.hcmut.bkjob.service.RecruiterService;
import com.hcmut.bkjob.service.S3Service;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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
    public UserResponse update(UUID userId, RecruiterUpdateRequest request, MultipartFile avatar) throws IOException {
        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String emailRequest = SecurityContextHolder.getContext().getAuthentication().getName();
        if(!emailRequest.equals(user.getEmail()))
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        Recruiter recruiter = user.getRecruiter();
        if(recruiter == null)
            throw new AppException(ErrorCode.RECRUITER_NOT_FOUND);
        if(avatar != null){
            String avatarUrl = s3Service.uploadFile(avatar, FolderName.bkjobImage);
            s3Service.deleteFile(user.getAvatarUrl());
            user.setAvatarUrl(avatarUrl);
        }
        recruiterMapper.updateRecruiter(request, recruiter, address);
        recruiter.setUser(user);
        user.setRecruiter(recruiter);
        userRepository.save(user);
        recruiterRepository.save(recruiter);
        return userMapper.toResponse(user);
    }
}