package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.EmailSendRequest;
import com.hcmut.bkjob.dto.request.EmailVerifyRequest;
import com.hcmut.bkjob.dto.response.EmailResponse;
import com.hcmut.bkjob.dto.response.EmailVerifyResponse;

public interface EmailService {
    EmailResponse sendEmail(EmailSendRequest request);
    void sendOtpEmail(String email);
    void sendChangePasswordEmail(String email);
    void sendWellcomeToApplication(String email);
    EmailVerifyResponse verifyEmail(EmailVerifyRequest request);
}
