package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Message;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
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

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversation.id = :conversationId
        AND m.createdAt < :before
        ORDER BY m.createdAt DESC
        LIMIT :limit
    """)
    List<Message> findMessagesBefore(
            @Param("conversationId") UUID conversationId,
            @Param("before") Instant before,
            @Param("limit") int limit
    );

    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM Message m
        WHERE m.conversation.id = :conversationId
          AND m.createdAt < :before
    """)
    boolean existsOlderMessages(
            @Param("conversationId") UUID conversationId,
            @Param("before") Instant before
    );

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversation.id = :conversationId
        ORDER BY m.createdAt DESC
        LIMIT 1
    """)
    Message findLastMessage(UUID conversationId);

}
