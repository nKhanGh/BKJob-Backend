package com.hcmut.bkjob.dto.response;


import com.hcmut.bkjob.dto.PageResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationDetailResponse {
    UUID id;
    UUID otherUserId;
    String otherUserName;
    String otherUserAvatar;
    PageResponse<MessageResponse> messages;
}
