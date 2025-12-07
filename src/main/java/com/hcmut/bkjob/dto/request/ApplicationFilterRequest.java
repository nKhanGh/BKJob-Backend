package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.ApplicationStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationFilterRequest {
    String keyword;
    ApplicationStatus applicationStatus;

}
