package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.AuthenticationRequest;
import com.hcmut.bkjob.dto.request.LogoutRequest;
import com.hcmut.bkjob.dto.response.AuthenticationResponse;
import com.hcmut.bkjob.dto.response.LogoutResponse;
import com.nimbusds.jose.JOSEException;

public interface AuthenticationService {
    AuthenticationResponse login(AuthenticationRequest request) throws JOSEException;
    LogoutResponse logout(LogoutRequest request);
}
