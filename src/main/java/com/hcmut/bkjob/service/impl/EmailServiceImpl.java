package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.EmailRequest;
import com.hcmut.bkjob.dto.request.EmailSendRequest;
import com.hcmut.bkjob.dto.request.MailSender;
import com.hcmut.bkjob.dto.response.EmailResponse;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.httpClient.EmailClient;
import com.hcmut.bkjob.service.EmailService;
import com.hcmut.bkjob.service.RedisService;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class EmailServiceImpl implements EmailService {
    EmailClient emailClient;

    @NonFinal
    @Value("${email.apiKey}")
    String apiKey;

    @NonFinal
    @Value("${email.mailSender}")
    String mailSender;
    Random random = new Random();

    RedisService redisService;

    String generate6Digit(String email){
        int number = random.nextInt(1000000);
        String code = "%06d".formatted(number);
        redisService.setValue("OTP:" + email, code, 1, TimeUnit.MINUTES);
        redisService.setValue("OTP_ATTEMPTS:" + email, "0", 1, TimeUnit.MINUTES);
        return code;
    }

    @KafkaListener(topics = "otp-sending")
    public void sendOtpEmail(String email){
        log.info(email);
    }

    @Override
    public EmailResponse sendEmail(EmailSendRequest request) {
        EmailRequest emailRequest = EmailRequest.builder()
                .sender(MailSender.builder()
                        .name("BKJOB")
                        .email(mailSender)
                        .build()
                )
                .to(List.of(request.getMailRecipient()))
                .subject(request.getSubject())
                .htmlContent(request.getHtmlContent())
                .build();
        try{
            return emailClient.sendEmail(apiKey, emailRequest);
        } catch(FeignException e){
            throw new AppException(ErrorCode.CANNOT_SEND_EMAIL);
        }
    }
}
