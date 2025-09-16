package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.EmailRequest;
import com.hcmut.bkjob.dto.request.EmailSendRequest;
import com.hcmut.bkjob.dto.request.MailSender;
import com.hcmut.bkjob.dto.response.EmailResponse;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.httpClient.EmailClient;
import com.hcmut.bkjob.service.EmailService;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailServiceImpl implements EmailService {
    EmailClient emailClient;

    @NonFinal
    @Value("${email.apiKey}")
    String apiKey;

    @NonFinal
    @Value("${email.mailSender}")
    String mailSender;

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
