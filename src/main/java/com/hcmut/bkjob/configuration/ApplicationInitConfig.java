package com.hcmut.bkjob.configuration;


import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import com.hcmut.bkjob.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;
    String name = "admin@gmail.com";

    @Bean
    ApplicationRunner initApplicationRunner(UserRepository userRepository) {
        return args -> {
            if(userRepository.findByEmail(name).isEmpty()) {
                User user = User.builder()
                        .email(name)
                        .password(passwordEncoder.encode("admin@12345678"))
                        .type(UserType.ADMIN)
                        .status(UserStatus.ACTIVE)
                        .avatarUrl("https://bkjobfile.s3.ap-southeast-2.amazonaws.com/bkjobImage/admin.jpg")
                        .build();
                userRepository.save(user);
                log.info("Admin account has been created!");
            }
        };
    }
}
