package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {
    private UUID id;
    private String district; // huyện
    private String province; // tỉnh
}