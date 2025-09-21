package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.repository.JobSearchRepository;
import com.hcmut.bkjob.service.KafkaService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "KAFKA-SERVICE")
public class KafkaServiceImpl implements KafkaService {
    private final JobSearchRepository jobSearchRepository;

    @KafkaListener(topics = "save-job-to-elastic-search", groupId = "job-elastic-search")
    @Override
    public void saveJobToElasticSearch(JobDocument jobDocument, Acknowledgment acknowledgment) {
        try {
            if(jobDocument != null && !jobSearchRepository.existsById(jobDocument.getId())) {
                jobSearchRepository.save(jobDocument);
                log.info("save job to elastic-search successfully");
                acknowledgment.acknowledge();
            }
            else {
                log.error("save job to elastic-search failed");
            }
        } catch (Exception e) {
            log.error("Error while saving message to Elasticsearch: {}", e.getMessage());
            throw e;
        }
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
