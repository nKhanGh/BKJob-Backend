package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportResponse {
    UUID id;
    UserResponse reporter;
    Object target;
    String reason;
    ReportStatus status;
    ReportType type;
    Instant createdAt;
}
