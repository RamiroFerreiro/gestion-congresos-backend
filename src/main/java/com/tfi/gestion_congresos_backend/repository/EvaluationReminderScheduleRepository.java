package com.tfi.gestion_congresos_backend.repository;

import com.tfi.gestion_congresos_backend.entities.EvaluationReminderSchedule;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EvaluationReminderScheduleRepository extends JpaRepository<EvaluationReminderSchedule, Long> {
    Optional<EvaluationReminderSchedule> findByCongressIdAndScheduleRevision(Long congressId, long revision);
    @Modifying
    @Query("update EvaluationReminderSchedule s set s.superseded = true where s.congressId = :id and s.superseded = false")
    void supersede(@Param("id") Long congressId);
}
