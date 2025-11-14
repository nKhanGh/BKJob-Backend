package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.AdminActionType;
import com.hcmut.bkjob.enums.ReportType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdminActionResponse {
    UUID id;
    UserResponse admin;
    UUID targetId;
    ReportType targetType;
    AdminActionType actionType;
    String reason;
}
