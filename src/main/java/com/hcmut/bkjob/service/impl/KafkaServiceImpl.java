package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.service.KafkaService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KafkaServiceImpl implements KafkaService {
    KafkaTemplate<String, String> kafkaTemplate;
    @Override
    public void sendOtpMessage(String email) {
            kafkaTemplate.send("otp-sending", email);
    }

    @Override
    public void sendChangePasswordEmail(String email) {
        kafkaTemplate.send("change-password-email", email);
    }

    @Override
    public void sendWellcomeToApplication(String email) {
        kafkaTemplate.send("welcome-to-application", email);
    }
}
