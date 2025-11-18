package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.UserActionType;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.enums.UserType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "user_actions")
public class UserAction extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", referencedColumnName = "id")
    User actor;
    UUID targetId;

    @Enumerated(EnumType.STRING)
    ReportType targetType;

    @Enumerated(EnumType.STRING)
    UserType actorType;

    @Enumerated(EnumType.STRING)
    UserActionType actionType;
    String reason;

    @Column(columnDefinition = "TEXT")
    String oldData;

    @Column(columnDefinition = "TEXT")
    String newData;
}


