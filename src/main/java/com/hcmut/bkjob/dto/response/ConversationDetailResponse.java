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
    boolean hasMore;
    PageResponse<MessageResponse> messages;
    String otherUserAvatar;
    UUID otherUserId;
    String otherUserEmail;
    String otherUserName;
}
