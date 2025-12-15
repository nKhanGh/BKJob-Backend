package com.hcmut.bkjob.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailVerifyResponse {
    boolean valid;
    String accessToken;
    String refreshToken;
}
