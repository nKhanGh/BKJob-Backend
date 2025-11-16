package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.AdminActionType;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.enums.UserType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserActionResponse {
    UUID id;
    UserResponse actor;
    Object target;
    UserType actorType;
    ReportType targetType;
    AdminActionType actionType;
    String reason;
    String oldData;
    String newData;
    Instant createdAt;
}
