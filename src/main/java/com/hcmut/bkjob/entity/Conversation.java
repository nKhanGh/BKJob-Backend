package com.hcmut.bkjob.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "conversations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Conversation extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "f_user_id")
    User fUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "s_user_id")
    User sUser;

    Instant lastMessageAt;

    @OneToMany(mappedBy = "conversation")
    List<Message> messages;

    public boolean containsUser(UUID userId) {
        return fUser.getId().equals(userId) || sUser.getId().equals(userId);
    }

    public User getOtherUser(UUID currentUserId) {
        return fUser.getId().equals(currentUserId) ? sUser : fUser;
    }
}
