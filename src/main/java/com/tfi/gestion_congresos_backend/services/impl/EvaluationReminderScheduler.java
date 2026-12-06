package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.entities.CongressParticipant;
import com.tfi.gestion_congresos_backend.enums.RoleName;
import com.tfi.gestion_congresos_backend.repository.CongressParticipantRepository;
import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "evaluation-reminder.enabled", havingValue = "true", matchIfMissing = true)
public class EvaluationReminderScheduler {
    private final CongressRepository congresses;
    private final CongressParticipantRepository participants;
    private final EvaluationReminderWorker worker;
    private final EvaluationReminderSchedules schedules;

    @Scheduled(fixedDelayString = "${evaluation-reminder.poll-ms:60000}")
    public void poll() {
        for (String code : congresses.findDueReminderCongressCodes(DateUtils.now())) {
            try {
                schedules.bootstrap(code);
                for (CongressParticipant participant : participants.findActiveEnabledParticipantsByCongressCodeAndRole(code, RoleName.ADMINISTRATOR)) {
                    try { worker.attempt(code, participant.getUser().getUserId()); }
                    catch (RuntimeException e) { log.error("Error procesando recordatorio de {}", code, e); }
                }
            } catch (RuntimeException e) { log.error("Error consultando administradores de {}", code, e); }
        }
    }
}
