package com.tfi.gestion_congresos_backend.repository;

import com.tfi.gestion_congresos_backend.entities.EvaluationReminderRecipient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationReminderRecipientRepository extends JpaRepository<EvaluationReminderRecipient, Long> {
    Optional<EvaluationReminderRecipient> findByCongressIdAndScheduleRevisionAndUserId(Long congressId, long revision, Long userId);
}
