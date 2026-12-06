package com.tfi.gestion_congresos_backend.dtos.paper;

import java.util.List;
import java.time.LocalDateTime;
import com.tfi.gestion_congresos_backend.enums.EvaluationReleaseMode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewerInboxResponseDTO {
    private String congressCode;
    private String congressName;
    @Schema(description = "Modalidad de publicación de evaluaciones")
    private EvaluationReleaseMode evaluationReleaseMode;
    @Schema(description = "Fecha informativa en horario de Argentina; no publica evaluaciones", nullable = true, example = "2026-12-15T09:00:00")
    private LocalDateTime plannedEvaluationReleaseDate;
    private int totalAssigned;
    private List<ReviewerInboxPaperDTO> papers;
}
