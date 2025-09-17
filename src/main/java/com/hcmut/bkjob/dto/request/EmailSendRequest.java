package com.hcmut.bkjob.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailSendRequest {
    MailRecipient mailRecipient;
    String subject;
    String htmlContent;
}
