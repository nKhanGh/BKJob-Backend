package com.hcmut.bkjob.service;


import com.hcmut.bkjob.entity.JobDocument;
import org.springframework.kafka.support.Acknowledgment;

public interface KafkaService {
    void saveJobToElasticSearch(JobDocument jobDocument, Acknowledgment acknowledgment);
    void sendChangePasswordEmail(String email);
    void sendWellcomeToApplication(String email);
}
