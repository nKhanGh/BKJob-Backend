package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.RegisterRequest;
import com.hcmut.bkjob.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    User toUser(RegisterRequest request){
        return User.builder()
                .email(request.getEmail())
                .build();
    }
}
