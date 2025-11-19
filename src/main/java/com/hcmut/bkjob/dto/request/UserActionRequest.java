package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.UserActionType;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.enums.UserType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserActionRequest {
    UUID actorId;
    UUID targetId;
    UserType actorType;
    ReportType targetType;
    UserActionType actionType;
    String reason;
    String oldData;
    String newData;
}
