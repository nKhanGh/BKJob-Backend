package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.UserActionResponse;
import com.hcmut.bkjob.entity.UserAction;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.service.JobService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminActionMapper {
    UserMapper userMapper;
    JobService jobService;
    UserService userService;



    public UserActionResponse toResponse(UserAction adminAction){
        return UserActionResponse.builder()
                .target(adminAction.getTargetType() == ReportType.JOB
                        ? jobService.getJobById(adminAction.getTargetId())
                        : userService.getUserById(adminAction.getTargetId())
                )
                .reason(adminAction.getReason())
                .id(adminAction.getId())
                .actor(userMapper.toResponse(adminAction.getActor()))
                .actionType(adminAction.getActionType())
                .targetType(adminAction.getTargetType())
                .createdAt(adminAction.getCreatedAt())
                .build();
    }
}
