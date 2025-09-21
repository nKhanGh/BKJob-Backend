package com.hcmut.bkjob.service;


import org.springframework.kafka.support.SendResult;

public interface KafkaService {
    void sendOtpMessage(String email);
    void sendChangePasswordEmail(String email);
    void sendWellcomeToApplication(String email);
}
