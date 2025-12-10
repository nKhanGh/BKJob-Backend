package com.hcmut.bkjob.dto.request;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RecruiterUpdateRequest {
    String companyName;
    UUID addressId;
    String description;
    String reason;
    String employeesSize;
    List<UUID> industryIds;
}
