package com.hcmut.bkjob.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobSearchRequestForRecruiter {
    private String keyword;
    private String status;
    private String type;
    private String workLocation;
}
