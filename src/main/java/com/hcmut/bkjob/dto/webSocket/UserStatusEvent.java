package com.hcmut.bkjob.dto.webSocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class UserStatusEvent {
    private String userId;
    private boolean online;
    private Instant timestamp = Instant.now();
}
