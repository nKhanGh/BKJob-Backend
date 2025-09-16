package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.AuthenticationRequest;
import com.hcmut.bkjob.dto.request.IntrospectRequest;
import com.hcmut.bkjob.dto.request.LogoutRequest;
import com.hcmut.bkjob.dto.request.RefreshTokenRequest;
import com.hcmut.bkjob.dto.response.AuthenticationResponse;
import com.hcmut.bkjob.dto.response.IntrospectResponse;
import com.hcmut.bkjob.dto.response.LogoutResponse;
import com.hcmut.bkjob.dto.response.RefreshTokenResponse;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface AuthenticationService {
    AuthenticationResponse login(AuthenticationRequest request) throws JOSEException;
    LogoutResponse logout(LogoutRequest request) throws ParseException, JOSEException;
    IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException;
    RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException;
}
