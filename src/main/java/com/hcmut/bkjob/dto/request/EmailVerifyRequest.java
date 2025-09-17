package com.hcmut.bkjob.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailVerifyRequest {
    @Email
    String email;
    @Size(min=6, max=6, message="VERIFY_CODE_INVALID")
    String verifyCode;
}
