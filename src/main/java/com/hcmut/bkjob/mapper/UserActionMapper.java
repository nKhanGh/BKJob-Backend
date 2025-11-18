package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.UserActionRequest;
import com.hcmut.bkjob.dto.response.UserActionResponse;
import com.hcmut.bkjob.entity.UserAction;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.JobService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserActionMapper {
    UserMapper userMapper;
    JobMapper jobMapper;
    JobRepository jobRepository;
    UserRepository userRepository;

    public UserActionResponse toResponse(UserAction adminAction){
        return UserActionResponse.builder()
                .target(adminAction.getTargetType() == ReportType.JOB
                        ? jobMapper.toResponse(jobRepository.findById(adminAction.getTargetId())
                            .orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_FOUND)))
                        : userMapper.toResponse(userRepository.findById(adminAction.getTargetId())
                            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                )
                .reason(adminAction.getReason())
                .id(adminAction.getId())
                .actor(userMapper.toResponse(adminAction.getActor()))
                .actionType(adminAction.getActionType())
                .targetType(adminAction.getTargetType())
                .createdAt(adminAction.getCreatedAt())
                .oldData(adminAction.getOldData())
                .build();
    }

    public UserAction toEntity(UserActionRequest request){
        return UserAction.builder()
                .actor(userRepository.findById(request.getActorId())
                        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                .targetId(request.getTargetId())
                .targetType(request.getTargetType())
                .actorType(request.getActorType())
                .actionType(request.getActionType())
                .reason(request.getReason())
                .oldData(request.getOldData())
                .newData(request.getNewData())
                .build();
    }
}
