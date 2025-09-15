package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.AuthenticationRequest;
import com.hcmut.bkjob.dto.response.AuthenticationResponse;
import com.hcmut.bkjob.service.AuthenticationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements AuthenticationService {
    @Override
    public AuthenticationResponse login(AuthenticationRequest request) {
        return null;
    }
}
