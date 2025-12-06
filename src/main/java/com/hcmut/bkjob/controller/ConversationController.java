package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.response.ConversationDetailResponse;
import com.hcmut.bkjob.dto.response.ConversationResponse;
import com.hcmut.bkjob.service.ConversationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/conversations")
public class ConversationController {
    ConversationService conversationService;

    @GetMapping
    ApiResponse<List<ConversationResponse>> getMyConversations() {
        return ApiResponse.<List<ConversationResponse>>builder()
                .result(conversationService.getMyConversations())
                .build();
    }

    @GetMapping("/{conversationId}")
    ApiResponse<ConversationDetailResponse> getConversationDetail(@PathVariable UUID conversationId, @RequestParam Instant before, @RequestParam int size) {
        return ApiResponse.<ConversationDetailResponse>builder()
                .result(conversationService.getConversationDetail(conversationId, before, size))
                .build();
    }

    @GetMapping("/with/{receiverId}")
    ApiResponse<ConversationDetailResponse> getConversationWith(@PathVariable UUID receiverId, @RequestParam Instant before, @RequestParam int size){
        return ApiResponse.<ConversationDetailResponse>builder()
                .result(conversationService.getConversationWith(receiverId, before, size))
                .build();
    }

    @GetMapping("/search")
    ApiResponse<List<ConversationResponse>> searchConversation(@RequestParam String keyword){
        return ApiResponse.<List<ConversationResponse>>builder()
                .result(conversationService.searchConversations(keyword))
                .build();
    }


}
