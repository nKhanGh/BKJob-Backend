package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.dto.PageResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationDashboardResponse {
    long totalCount;
    long pendingCount;
    long acceptedCount;
    long rejectedCount;
}
