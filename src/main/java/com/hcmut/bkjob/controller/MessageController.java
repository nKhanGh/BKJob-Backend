package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.service.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/messages")
public class MessageController {
    MessageService messageService;

    @PostMapping()
    ApiResponse<MessageResponse> sendMessage(@RequestBody MessageSendRequest request){
        return ApiResponse.<MessageResponse>builder()
                .result(messageService.sendMessage(request))
                .build();
    }

    @PatchMapping("/{conversationId}")
    ApiResponse<Void> markAsRead(@PathVariable UUID conversationId){
        messageService.markAsRead(conversationId);
        return ApiResponse.<Void>builder()
                .message("Mark as read successfully")
                .build();
    }

    @GetMapping("/unread-count")
    ApiResponse<Long> getTotalUnreadCount(){
        return ApiResponse.<Long>builder()
                .result(messageService.getTotalUnreadCount())
                .build();
    }

}
