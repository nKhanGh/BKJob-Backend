package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.EmailSendRequest;
import com.hcmut.bkjob.dto.response.EmailResponse;

public interface EmailService {
    public EmailResponse sendEmail(EmailSendRequest request);
    void sendOtpEmail(String email);
}
