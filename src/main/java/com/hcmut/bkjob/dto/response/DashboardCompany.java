package com.hcmut.bkjob.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardCompany {
    long applyCount;
    double applyRatio;
    String avatarUrl;
    String companyName;
    String district;
    String province;
    UUID userId;
}
