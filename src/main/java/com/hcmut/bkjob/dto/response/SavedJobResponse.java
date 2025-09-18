package com.hcmut.bkjob.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedJobResponse {
    private UUID id;
    private UserResponse jobSeeker;   // thông tin job seeker (user)
    private JobResponse job;     // thông tin job
}