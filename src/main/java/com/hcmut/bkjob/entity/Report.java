package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Auditable;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "reports")
public class Report extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    User reporter;

    UUID targetId;
    String reason;
    @Enumerated(EnumType.STRING)
    ReportStatus status;
    @Enumerated(EnumType.STRING)
    ReportType type;
}
