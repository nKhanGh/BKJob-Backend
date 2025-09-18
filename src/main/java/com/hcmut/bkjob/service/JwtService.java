package com.hcmut.bkjob.service;

import com.hcmut.bkjob.entity.User;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.KeyLengthException;
import com.nimbusds.jwt.SignedJWT;

import java.text.ParseException;

public interface JwtService {
    String generateToken(User user, boolean isAccess) throws JOSEException;
    SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException;
}
