package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.entities.EvaluationReminderSchedule;
import com.tfi.gestion_congresos_backend.enums.EvaluationReleaseMode;
import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.repository.EvaluationReminderScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class EvaluationReminderSchedules {
    private final EvaluationReminderScheduleRepository schedules;
    private final CongressRepository congresses;

    public void changed(Congress congress) {
        schedules.supersede(congress.getCongressId());
        ensure(congress);
    }

    public void ensure(Congress congress) {
        if (congress.getEvaluationReleaseMode() != EvaluationReleaseMode.BATCH || congress.getPlannedEvaluationReleaseDate() == null) return;
        if (schedules.findByCongressIdAndScheduleRevision(congress.getCongressId(), congress.getEvaluationReminderRevision()).isPresent()) return;
        EvaluationReminderSchedule schedule = new EvaluationReminderSchedule();
        schedule.setCongressId(congress.getCongressId());
        schedule.setScheduleRevision(congress.getEvaluationReminderRevision());
        schedule.setPlannedDate(congress.getPlannedEvaluationReleaseDate());
        schedules.save(schedule);
    }

    @Transactional
    public void bootstrap(String code) {
        congresses.findByCodeForUpdate(code).ifPresent(this::ensure);
    }
}
