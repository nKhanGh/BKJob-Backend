package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.AuthenticationRequest;
import com.hcmut.bkjob.dto.response.AuthenticationResponse;

public interface AuthenticationService {
    AuthenticationResponse login(AuthenticationRequest request);
}
