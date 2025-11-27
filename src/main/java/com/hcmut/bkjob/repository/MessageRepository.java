package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Message;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findByConversationIdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);

    @Query("SELECT COUNT(m) FROM Message m " +
            "WHERE m.conversation.id = :conversationId " +
            "AND m.sender.id != :userId " +
            "AND m.readAt IS NULL")
    Long countUnreadMessages(
            @Param("conversationId") UUID conversationId,
            @Param("userId") UUID userId
    );

    @Query("SELECT m FROM Message m " +
            "WHERE m.conversation.id = :conversationId " +
            "AND m.sender.id != :userId " +
            "AND m.readAt IS NULL")
    List<Message> findUnreadMessages(
            @Param("conversationId") UUID conversationId,
            @Param("userId") UUID userId
    );
}
