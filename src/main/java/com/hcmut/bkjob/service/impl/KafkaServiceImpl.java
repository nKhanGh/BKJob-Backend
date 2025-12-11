package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.EmailSendRequest;
import com.hcmut.bkjob.dto.request.MailRecipient;
import com.hcmut.bkjob.dto.request.NotificationEvent;
import com.hcmut.bkjob.dto.request.NotificationRequest;
import com.hcmut.bkjob.entity.Application;
import com.hcmut.bkjob.entity.JobDocument;
import com.hcmut.bkjob.enums.NotificationType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.JobDocumentRepository;
import com.hcmut.bkjob.service.KafkaService;

import com.hcmut.bkjob.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "KAFKA-SERVICE")
public class KafkaServiceImpl implements KafkaService {
    private final JobDocumentRepository jobDocumentRepository;
    private final EmailServiceImpl emailService;
    private final NotificationService notificationService;

    @NonFinal
    @Value("${app.frontendUrl}")
    String baseUrl;

    @KafkaListener(topics = "save-job-to-elastic-search", groupId = "job-elastic-search")
    @Override
    public void saveJobToElasticSearch(JobDocument jobDocument, Acknowledgment acknowledgment) {
        try {
            if(jobDocument != null && !jobDocumentRepository.existsById(jobDocument.getId())) {
                jobDocumentRepository.save(jobDocument);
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




    @KafkaListener(topics = "update-job-to-elastic-search", groupId = "job-elastic-search")
    public void updateJobInElasticSearch(JobDocument jobDocument, Acknowledgment ack){
        try{
            if(jobDocument != null && !jobDocumentRepository.existsById(jobDocument.getId())) {
                jobDocumentRepository.save(jobDocument);
                ack.acknowledge();
            } else {
                throw new AppException(ErrorCode.JOB_NOT_FOUND);
            }
        } catch (Exception e) {
            log.error("Error updating job in Elasticsearch: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    @KafkaListener(topics = "notification-realtime", groupId = "notification-service")
    public void sendNotification(NotificationRequest request, Acknowledgment ack) {
        notificationService.createAndSendNotification(request);
        ack.acknowledge();
    }

    @Override
    @KafkaListener(topics = "welcome-to-application", groupId = "email-service")
    public void sendWelcomeToApplication(String email) {
        String name = email.substring(0, email.indexOf('@'));
        String welcomeHtml = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <style>
            body {
              font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
              background: linear-gradient(135deg, #f5f7fa 0%%, #c3cfe2 100%%);
              margin: 0;
              padding: 20px;
              min-height: 100vh;
            }
            .container {
              max-width: 500px;
              margin: 0 auto;
              background: #ffffff;
              border-radius: 16px;
              box-shadow: 0 8px 32px rgba(7, 149, 223, 0.15);
              overflow: hidden;
            }
            .header {
              background: linear-gradient(135deg, #0795DF 0%%, #0568a3 100%%);
              padding: 40px 30px;
              text-align: center;
            }
            .logo {
              font-size: 32px;
              font-weight: 700;
              color: #ffffff;
              margin: 0;
              letter-spacing: 1px;
            }
            .subtitle {
              color: rgba(255, 255, 255, 0.9);
              font-size: 14px;
              margin: 8px 0 0 0;
            }
            .content {
              padding: 50px 40px;
              text-align: center;
              background: #ffffff;
            }
            .icon {
              width: 60px;
              height: 60px;
              background: linear-gradient(135deg, #0795DF 0%%, #0568a3 100%%);
              border-radius: 50%%;
              text-align: center;
              line-height: 60px;
              margin: 0 auto 25px;
              font-size: 28px;
              color: white;
            }
            .title {
              font-size: 26px;
              font-weight: 600;
              color: #2c3e50;
              margin-bottom: 15px;
              line-height: 1.2;
            }
            .text {
              font-size: 16px;
              color: #5a6c7d;
              margin-bottom: 35px;
              line-height: 1.6;
              max-width: 380px;
              margin-left: auto;
              margin-right: auto;
            }
            .button {
              display: inline-block;
              padding: 16px 32px;
              background: linear-gradient(135deg, #0795DF 0%%, #0568a3 100%%);
              color: #fff;
              text-decoration: none;
              border-radius: 25px;
              font-weight: 600;
              font-size: 16px;
              transition: all 0.3s ease;
              box-shadow: 0 4px 15px rgba(7, 149, 223, 0.3);
              letter-spacing: 0.5px;
            }
            .button:hover {
              transform: translateY(-2px);
              box-shadow: 0 6px 20px rgba(7, 149, 223, 0.4);
            }
            .footer {
              padding: 30px 40px;
              font-size: 14px;
              color: #8492a6;
              text-align: center;
              background: #f8fafc;
              border-top: 1px solid #e1e8ed;
            }
            .footer p {
              margin: 5px 0;
              line-height: 1.5;
            }
            @media (max-width: 600px) {
              body {
                padding: 10px;
              }
              .container {
                margin: 0;
                border-radius: 12px;
              }
              .header {
                padding: 30px 20px;
              }
              .content {
                padding: 30px 25px;
              }
              .footer {
                padding: 20px 25px;
              }
              .logo {
                font-size: 28px;
              }
              .title {
                font-size: 22px;
              }
              .button {
                padding: 14px 28px;
                font-size: 15px;
              }
            }
          </style>
        </head>
        <body>
          <div class="container">
            <div class="header">
              <div class="logo">BKJob</div>
              <p class="subtitle">Your Career Journey Starts Here</p>
            </div>
            <div class="content">
              <div class="icon">🎉</div>
              <h1 class="title">Welcome to BKJob, %s!</h1>
              <p class="text">
                We’re excited to have you join our community.
                Your account has been successfully created, and you’re now ready to explore career opportunities with us. 🚀
              </p>
              <a href="%s" class="button" style="color: #ffffff !important;">Get Started</a>
            </div>
            <div class="footer">
              <p><strong>Need help?</strong> Contact our support team anytime.</p>
              <p>BKJob Team | support@bkjob.com</p>
              <p style="color: #a0aec0; font-size: 12px;">© 2025 BKJob. All rights reserved.</p>
            </div>
          </div>
        </body>
        </html>
        """.formatted(name, baseUrl);
        MailRecipient mailRecipient = emailService.createRecipient(email);
        EmailSendRequest request = EmailSendRequest
                .builder()
                .mailRecipient(mailRecipient)
                .subject("Welcome to BKJob")
                .htmlContent(welcomeHtml)
                .build();
        try{
            emailService.sendEmail(request);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
