package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.ConversationResponse;
import com.hcmut.bkjob.dto.response.MessageResponse;

import java.util.List;
import java.util.UUID;

public interface MessageService {
    public MessageResponse sendMessage(MessageSendRequest request);
    public void markAsRead(UUID conversationId);
    public Long getTotalUnreadCount();
}
