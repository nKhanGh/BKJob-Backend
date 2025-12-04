package com.hcmut.bkjob.configuration;

import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.JwtService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.text.ParseException;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class WebSocketSecurityConfig implements WebSocketMessageBrokerConfigurer {

    JwtService jwtService;
    UserRepository userRepository; // ✅ Thêm UserRepository

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                assert accessor != null;
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String token = accessor.getFirstNativeHeader("Authorization");

                    log.info("🔍 CONNECT command received");
                    log.info("🔍 Authorization header: {}", token);

                    if (token != null && token.startsWith("Bearer ")) {
                        token = token.substring(7);
                        try{
                            SignedJWT signedJWT = jwtService.verifyToken(token, false);
                            String email = signedJWT.getJWTClaimsSet().getSubject();

                            log.info("🔍 Extracted email from JWT: '{}'", email);

                            // ✅ Verify user tồn tại
                            User user = userRepository.findByEmail(email)
                                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

                            log.info("✅ User found: {}", user.getId());

                            // ✅ Tạo authentication với EMAIL (không phải userId)
                            UsernamePasswordAuthenticationToken auth =
                                    new UsernamePasswordAuthenticationToken(email, null, null);

                            // ✅ Set vào accessor
                            accessor.setUser(auth);

                            log.info("✅ Principal set: {}", accessor.getUser().getName());

                        } catch (ParseException | JOSEException e) {
                            log.error("❌ JWT verification failed", e);
                            throw new RuntimeException(e);
                        } catch (AppException e) {
                            log.error("❌ User not found", e);
                            throw new RuntimeException(e);
                        }
                    } else {
                        log.error("❌ No valid Authorization header");
                        throw new AppException(ErrorCode.UNAUTHENTICATED);
                    }
                }
                return message;
            }
        });
    }
}