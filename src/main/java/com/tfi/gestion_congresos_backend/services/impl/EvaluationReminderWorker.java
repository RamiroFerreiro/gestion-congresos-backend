package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.entities.*;
import com.tfi.gestion_congresos_backend.enums.*;
import com.tfi.gestion_congresos_backend.repository.*;
import com.tfi.gestion_congresos_backend.utils.DateUtils;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Slf4j
public class EvaluationReminderWorker {
    private final CongressRepository congresses;
    private final CongressParticipantRepository participants;
    private final EvaluationRepository evaluations;
    private final EvaluationReminderRecipientRepository recipients;
    private final AsyncEmailSender sender;

    @Transactional
    public void attempt(String code, Long userId) {
        Congress congress = congresses.findByCodeForUpdate(code).orElse(null);
        if (congress == null || congress.getEvaluationReleaseMode() != EvaluationReleaseMode.BATCH
                || congress.getPlannedEvaluationReleaseDate() == null
                || congress.getPlannedEvaluationReleaseDate().isAfter(DateUtils.now())
                || !evaluations.existsByPaper_Congress_CodeAndIsReleasedFalse(code)) return;
        User user = participants.findActiveEnabledParticipantsByCongressCodeAndRole(code, RoleName.ADMINISTRATOR)
                .stream().map(CongressParticipant::getUser).filter(u -> u.getUserId().equals(userId))
                .findFirst().orElse(null);
        if (user == null) return;
        EvaluationReminderRecipient record = recipients.findByCongressIdAndScheduleRevisionAndUserId(
                congress.getCongressId(), congress.getEvaluationReminderRevision(), userId).orElseGet(() -> {
                    EvaluationReminderRecipient r = new EvaluationReminderRecipient();
                    r.setCongressId(congress.getCongressId());
                    r.setScheduleRevision(congress.getEvaluationReminderRevision());
                    r.setUserId(userId);
                    r.setPlannedDate(congress.getPlannedEvaluationReleaseDate());
                    return r;
                });
        if (record.isSent() || (record.getNextAttempt() != null && record.getNextAttempt().isAfter(DateUtils.now()))) return;
        record.setAttempts(record.getAttempts() + 1);
        record.setEmail(user.getEmail());
        try {
            sender.sendTextEmailObserved(user.getEmail(), "C4T · Recordatorio de publicación de evaluaciones",
                    "Congreso: " + congress.getName() + " (" + code + ")\nFecha planificada: "
                    + congress.getPlannedEvaluationReleaseDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    + " (Argentina).\nHay evaluaciones pendientes. La administración debe publicarlas manualmente.");
            record.setSent(true);
            record.setLastError(null);
            record.setNextAttempt(null);
        } catch (RuntimeException e) {
            log.error("Falló recordatorio del congreso {} para usuario {}", code, userId, e);
            String error = e.toString();
            record.setLastError(error.substring(0, Math.min(error.length(), 1000)));
            record.setNextAttempt(DateUtils.now().plusMinutes(Math.min(60, 1L << Math.min(record.getAttempts() - 1, 6))));
        }
        recipients.save(record);
    }
}
