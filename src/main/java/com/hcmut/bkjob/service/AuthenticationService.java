package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.*;
import com.hcmut.bkjob.dto.response.*;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface AuthenticationService {
    AuthenticationResponse login(AuthenticationRequest request) throws JOSEException;
    LogoutResponse logout(LogoutRequest request) throws ParseException, JOSEException;
    IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException;
    RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException;
    UserResponse register(RegisterRequest request);
    EmailVerifyResponse verifyEmail(EmailVerifyRequest request) throws JOSEException;
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(PasswordResetRequest request);

}
