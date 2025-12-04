package com.hcmut.bkjob.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

    @Bean
    WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry){
                registry.addMapping("/**")
                        .allowedOriginPatterns("*")  // SỬA THÀNH allowedOriginPatterns
                        .allowedMethods("*")
                        .allowedHeaders("*")
                        .allowCredentials(true);  // GIỮ NGUYÊN TRUE
            }
        };
    }
}