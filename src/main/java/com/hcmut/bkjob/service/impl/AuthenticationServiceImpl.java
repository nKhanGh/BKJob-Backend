package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.*;
import com.hcmut.bkjob.dto.response.*;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.AuthenticationService;
import com.hcmut.bkjob.service.EmailService;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    RedisService redisService;
    KafkaTemplate<String, String> kafkaTemplate;
    private final EmailService emailService;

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
    public AuthenticationResponse login(AuthenticationRequest request) throws JOSEException {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String password = request.getPassword();
//        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        boolean authenticated = password.equals(user.getPassword());
        if(!authenticated) {
            throw new AppException(ErrorCode.PASSWORD_INCORRECT);
        }
        String accessToken = generateToken(user, true);
        String refreshToken = generateToken(user, false);
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    String generateToken(User user, boolean isAccess) throws JOSEException {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issuer("bkjob.com")
                .subject(user.getId().toString())
                .issueTime(new Date())
                .expirationTime(Date.from(
                        Instant.now().plus(isAccess ? accessDuration : refreshableDuration, ChronoUnit.SECONDS)
                ))
                .claim("scope", user.getType().toString())
                .claim("token_type", isAccess ? "access" : "refresh")
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader,payload);

        jwsObject.sign(new MACSigner(signerKey.getBytes()));
        return jwsObject.serialize();
    }

    SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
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
    void saveTokenToRedis(String token, boolean isRefresh) throws ParseException, JOSEException {
        SignedJWT signedJWT = verifyToken(token, isRefresh);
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
        verifyToken(request.getToken(), false);
        return IntrospectResponse.builder()
                .authenticated(true)
                .build();
    }

    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {
        String token = request.getRefreshToken();
        SignedJWT signedJwt = verifyToken(token, true);
        String userId = signedJwt.getJWTClaimsSet().getSubject();
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String accessToken = generateToken(user, true);
        return RefreshTokenResponse.builder()
                .accessToken(accessToken)
                .build();
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        String email = request.getEmail();
        if(userRepository.existsByEmail(email)){
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        kafkaTemplate.send("otp-sending", email);

        return RegisterResponse.builder().result(true).build();
    }

    @Override
    @PreAuthorize("hasAuthority('JOB_SEEKER')")
    public EmailVerifyResponse verifyEmail(EmailVerifyRequest request) {
        return emailService.verifyEmail(request);
    }
}
