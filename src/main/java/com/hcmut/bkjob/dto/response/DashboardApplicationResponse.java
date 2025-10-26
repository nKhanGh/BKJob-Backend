package com.hcmut.bkjob.dto.response;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardApplicationResponse {
    long acceptTotal;
    long rejectTotal;
    long pendingTotal;
    double acceptPercent;
    double rejectPercent;
    double pendingPercent;
}
