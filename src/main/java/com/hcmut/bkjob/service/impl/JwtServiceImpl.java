package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.service.JwtService;
import com.hcmut.bkjob.service.RedisService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JwtServiceImpl implements JwtService {
    RedisService redisService;

    @NonFinal
    @Value("${jwt.signerKey}")
    String signerKey;

    @NonFinal
    @Value("${jwt.accessDuration}")
    long accessDuration;

    @NonFinal
    @Value("${jwt.refreshDuration}")
    long refreshableDuration;

    @Override
    public String generateToken(User user, boolean isAccess) throws JOSEException {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issuer("bkjob.com")
                .subject(user.getEmail())
                .issueTime(new Date())
                .expirationTime(Date.from(
                        Instant.now().plus(isAccess ? accessDuration : refreshableDuration, ChronoUnit.SECONDS)
                ))
                .claim("scope", user.getType() != null ? user.getType().toString() : "NULL")
                .claim("token_type", isAccess ? "access" : "refresh")
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader,payload);

        jwsObject.sign(new MACSigner(signerKey.getBytes()));
        return jwsObject.serialize();
    }

    @Override
    public SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier jwsVerifier = new MACVerifier(signerKey.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        String tokenType = (String) signedJWT.getJWTClaimsSet().getClaim("token_type");
        if(!isRefresh && tokenType.equals("refresh")) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        Date expiryDate = signedJWT.getJWTClaimsSet().getExpirationTime();

        var verified = signedJWT.verify(jwsVerifier);

        String id = "auth:blacklist:" + signedJWT.getJWTClaimsSet().getJWTID();

        if(!verified || expiryDate.before(new Date())){
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        if(redisService.hasKey(id)){
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return signedJWT;
    }
}
