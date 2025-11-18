package com.hcmut.bkjob.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InactivateRequest {
    String reason;
}
