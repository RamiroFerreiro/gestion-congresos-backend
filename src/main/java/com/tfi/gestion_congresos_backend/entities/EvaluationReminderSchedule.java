package com.tfi.gestion_congresos_backend.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "evaluation_reminder_schedules", uniqueConstraints = @UniqueConstraint(name = "uk_reminder_schedule", columnNames = {"congress_id", "schedule_revision"}))
@Getter @Setter @NoArgsConstructor
public class EvaluationReminderSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "congress_id", nullable = false) private Long congressId;
    @Column(name = "schedule_revision", nullable = false) private long scheduleRevision;
    @Column(name = "planned_date", nullable = false) private LocalDateTime plannedDate;
    @Column(nullable = false) private boolean superseded;
}
