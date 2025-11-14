package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.AdminActionResponse;
import com.hcmut.bkjob.entity.AdminAction;
import org.springframework.stereotype.Component;

@Component
public class AdminActionMapper {
    UserMapper userMapper;
    public AdminActionResponse toResponse(AdminAction adminAction){
        return AdminActionResponse.builder()
                .targetId(adminAction.getTargetId())
                .reason(adminAction.getReason())
                .id(adminAction.getId())
                .admin(userMapper.toResponse(adminAction.getAdmin()))
                .actionType(adminAction.getActionType())
                .targetType(adminAction.getTargetType())
                .build();
    }
}
