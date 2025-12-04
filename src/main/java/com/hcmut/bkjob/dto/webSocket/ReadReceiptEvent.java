package com.hcmut.bkjob.dto.webSocket;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadReceiptEvent {
    private UUID conversationId;
    private int messageCount;
    private Instant timestamp = Instant.now();
}
