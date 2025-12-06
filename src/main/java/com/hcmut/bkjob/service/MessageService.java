package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.ConversationResponse;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.entity.User;

import java.util.List;
import java.util.UUID;

public interface MessageService {
    public MessageResponse sendMessage(MessageSendRequest request, User sender);
    public void markAsRead(UUID conversationId, UUID currentUserId);
    public Long getTotalUnreadCount();
}
