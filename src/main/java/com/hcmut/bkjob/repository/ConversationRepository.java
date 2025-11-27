package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Conversation;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    Optional<Conversation> findByFUser_IdAndSUser_Id(UUID fUser_Id, UUID sUser_Id);
    @Query("SELECT c FROM Conversation c " +
            "WHERE c.fUser.id = :userId OR c.sUser.id = :userId " +
            "ORDER BY c.lastMessageAt DESC")
    List<Conversation> findByUserId(@Param("userId") UUID userId);
}
