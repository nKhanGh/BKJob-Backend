package com.hcmut.bkjob.dto.response;

import lombok.*;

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
}