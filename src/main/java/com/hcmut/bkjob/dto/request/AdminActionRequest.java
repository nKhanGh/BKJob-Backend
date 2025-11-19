package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.UserActionType;
import com.hcmut.bkjob.enums.ReportType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdminActionRequest {
    UUID targetId;
    ReportType targetType;
    UserActionType actionType;
    String reason;
}
