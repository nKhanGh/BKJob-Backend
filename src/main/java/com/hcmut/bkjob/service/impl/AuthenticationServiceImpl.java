package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.*;
import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.*;
import com.nimbusds.jose.*;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {
    UserService userService;
    PasswordEncoder passwordEncoder;
    RedisService redisService;
    EmailService emailService;
    JwtService jwtService;

    @Override
    public AuthenticationResponse login(AuthenticationRequest request) throws JOSEException {
        User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if(user.getStatus() == UserStatus.PENDING)
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

//        String password = request.getPassword();
//        boolean authenticated = password.equals(user.getPassword());
        if(!authenticated) {
            throw new AppException(ErrorCode.PASSWORD_INCORRECT);
        }
        String accessToken = jwtService.generateToken(user, true);
        String refreshToken = jwtService.generateToken(user, false);
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }


    void saveTokenToRedis(String token, boolean isRefresh) throws ParseException, JOSEException {
        SignedJWT signedJWT = jwtService.verifyToken(token, isRefresh);
        String id = signedJWT.getJWTClaimsSet().getJWTID();
        long duration = signedJWT.getJWTClaimsSet().getExpirationTime().getTime() - System.currentTimeMillis();
        redisService.setValue("auth:blacklist:" + id, token, duration, TimeUnit.MILLISECONDS);
    }

    @Override
    public LogoutResponse logout(LogoutRequest request) throws ParseException, JOSEException {
        String accessToken = request.getAccessToken();
        String refreshToken = request.getRefreshToken();
        saveTokenToRedis(accessToken, false);
        saveTokenToRedis(refreshToken, true);
        return LogoutResponse.builder()
                .result(true)
                .build();
    }

    @Override
    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException {
        jwtService.verifyToken(request.getToken(), false);
        return IntrospectResponse.builder()
                .authenticated(true)
                .build();
    }

    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {
        String token = request.getRefreshToken();
        SignedJWT signedJwt = jwtService.verifyToken(token, true);
        String email = signedJwt.getJWTClaimsSet().getSubject();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String accessToken = jwtService.generateToken(user, true);
        String refreshToken = jwtService.generateToken(user, false);
        return RefreshTokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        UserResponse userResponse = userService.createUser(request, UserStatus.PENDING);
        emailService.sendOtpEmail(request.getEmail());
        return userResponse;
    }
    
    @Override
    public EmailVerifyResponse verifyEmail(EmailVerifyRequest request) throws JOSEException {
        User user = userService.findByEmail(request.getEmail()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        EmailVerifyResponse response =  emailService.verifyEmail(request);
        if(response.isValid()){
            userService.setStatus(request.getEmail(), UserStatus.VERIFIED);
            response.setAccessToken(jwtService.generateToken(user, true));
            response.setRefreshToken(jwtService.generateToken(user, false));
        }

        return response;
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String oldToken = redisService.getValue("RESET_PASSWORD:" + request.getEmail());
        if(oldToken != null) {
            redisService.deleteKey("RESET_PASSWORD:" + oldToken);
        }
        emailService.sendChangePasswordEmail(request.getEmail());
    }

    @Override
    public void resetPassword(PasswordResetRequest request) {
        String token = request.getToken();
        String email = redisService.getValue("RESET_PASSWORD:" + token);
        if(email == null){
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        redisService.deleteKey("RESET_PASSWORD:" + email);
        redisService.deleteKey("RESET_PASSWORD:" + token);
        userService.resetPassword(email, request.getPassword());
    }
}
