package com.tfi.gestion_congresos_backend.utils;

import com.tfi.gestion_congresos_backend.entities.Evaluation;
import com.tfi.gestion_congresos_backend.entities.Paper;
import com.tfi.gestion_congresos_backend.enums.PaperStatus;
import com.tfi.gestion_congresos_backend.enums.ReviewerInboxStatus;

public final class ReviewerInboxStatusResolver {
    private ReviewerInboxStatusResolver() {}

    public static ReviewerInboxStatus resolve(Paper paper, Evaluation latest) {
        // Un dictamen por lote no modifica el estado del trabajo hasta su publicación.
        if (latest != null && !latest.isReleased()
                && paper.getVersion().equals(latest.getEvaluatedVersion())) {
            return ReviewerInboxStatus.PENDING_RELEASE;
        }
        return switch (paper.getStatus()) {
            case UNDER_EVALUATION -> latest != null
                    && latest.isReleased()
                    && latest.getNewStatus() == PaperStatus.NEEDS_REVISION
                    && !paper.getVersion().equals(latest.getEvaluatedVersion())
                    ? ReviewerInboxStatus.REVISION_PENDING : ReviewerInboxStatus.EVALUATION_PENDING;
            case NEEDS_REVISION -> ReviewerInboxStatus.NEEDS_REVISION;
            case ACCEPTED -> ReviewerInboxStatus.ACCEPTED;
            case REJECTED -> ReviewerInboxStatus.REJECTED;
            case NOT_SUBMITTED -> throw new IllegalStateException("Un borrador no pertenece a la bandeja asignada.");
        };
    }
}
