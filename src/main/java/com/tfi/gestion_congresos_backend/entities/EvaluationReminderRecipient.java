package com.tfi.gestion_congresos_backend.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "evaluation_reminder_recipients", uniqueConstraints = @UniqueConstraint(name = "uk_reminder_recipient", columnNames = {"congress_id", "schedule_revision", "user_id"}))
@Getter @Setter @NoArgsConstructor
public class EvaluationReminderRecipient {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "congress_id", nullable = false) private Long congressId;
    @Column(name = "schedule_revision", nullable = false) private long scheduleRevision;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "planned_date", nullable = false) private LocalDateTime plannedDate;
    @Column(nullable = false) private boolean sent;
    @Column(nullable = false) private int attempts;
    private LocalDateTime nextAttempt;
    @Column(length = 1000) private String lastError;
    private String email;
}
