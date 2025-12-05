package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.response.ConversationDetailResponse;
import com.hcmut.bkjob.dto.response.ConversationResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ConversationService {
    public List<ConversationResponse> getMyConversations();
    public List<ConversationResponse> searchConversations(String keyword);
    public ConversationDetailResponse getConversationDetail(
            UUID conversationId,
            Instant before,
            int size
    );

    public ConversationDetailResponse getConversationWith(UUID receiverId, Instant before, int size);

}
