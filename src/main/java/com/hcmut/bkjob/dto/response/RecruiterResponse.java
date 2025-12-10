package com.hcmut.bkjob.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruiterResponse {
    private UUID userId;
    private String companyName;
    private AddressResponse address;
    private String description;
    private String employeesSize;
    private List<IndustryResponse> industries;
    private long applicationCount;
}