package com.hcmut.bkjob.dto.webSocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnreadCountEvent{
    private Long count;
    private Instant timestamp = Instant.now();
}
