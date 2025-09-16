package com.hcmut.bkjob;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
@EnableFeignClients
public class BkjobApplication {

    public static void main(String[] args) {
        SpringApplication.run(BkjobApplication.class, args);
    }

}
