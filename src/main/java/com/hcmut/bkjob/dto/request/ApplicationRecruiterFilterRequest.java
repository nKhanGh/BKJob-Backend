package com.hcmut.bkjob.dto.request;


import com.hcmut.bkjob.enums.ApplicationStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationRecruiterFilterRequest {
    String keyword;
    ApplicationStatus status;
    UUID industryId;
    boolean hasCv;
    boolean hasCoverLetter;
}
