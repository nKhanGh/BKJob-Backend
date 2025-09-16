package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.*;
import com.hcmut.bkjob.dto.response.EmailResponse;
import com.hcmut.bkjob.dto.response.EmailVerifyResponse;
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

    @Override
    @KafkaListener(topics = "otp-sending")
    public void sendOtpEmail(String email){
        String code = generate6Digit(email);
        MailRecipient to = MailRecipient.builder()
                .email(email)
                .name("You")
                .build();
        EmailSendRequest request = EmailSendRequest.builder()
                .mailRecipient(to)
                .subject("Verification code")
                .htmlContent("<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border-radius: 8px; overflow: hidden;\"><div style=\"background-color: #0795DF; color: white; text-align: center; padding: 20px; font-size: 22px; font-weight: bold;\">Verification Code</div><div style=\"background-color: #D6EAF8; padding: 20px; color: #333; font-size: 16px; line-height: 1.5;\"><p>To verify your account, enter this code in BKJob:</p><p style=\"font-size: 24px; font-weight: bold; text-align: center; margin: 20px 0;\">"+code+"</p><p>Verification codes expire after 60 minutes.</p><p>If you didn't request this code, you can ignore this message.</p></div></div>")
                .build();
        try{
            sendEmail(request);

        } catch (Exception e){
            e.printStackTrace();
        }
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

    @Override
    public EmailVerifyResponse verifyEmail(EmailVerifyRequest request) {
        String key = "OTP:" + request.getEmail();
        String attemptsKey = "OTP_ATTEMPTS:" + request.getEmail();
        Long attempts = redisService.increment(attemptsKey, 1);
        if(attempts != null && attempts > 5){
            throw new AppException(ErrorCode.TOO_MANY_ATTEMPTS);
        }
        boolean result = false;
        String savedCode = redisService.getValue(key);
        if(savedCode != null && savedCode.equals(request.getVerifyCode())){
            result = true;
            redisService.deleteKey(attemptsKey);
            redisService.deleteKey(key);
        }
        return EmailVerifyResponse.builder().valid(result).build();
    }
}
