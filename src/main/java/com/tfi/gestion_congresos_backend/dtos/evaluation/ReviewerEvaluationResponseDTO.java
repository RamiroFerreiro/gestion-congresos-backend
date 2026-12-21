package com.tfi.gestion_congresos_backend.dtos.evaluation;

import com.tfi.gestion_congresos_backend.entities.EvaluationContentSnapshot;
import com.tfi.gestion_congresos_backend.enums.EvaluationReleaseMode;
import com.tfi.gestion_congresos_backend.enums.ReviewerInboxStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewerEvaluationResponseDTO {
    private String paperCode;
    private String congressCode;
    private String congressName;
    private String title;
    private String thematicArea;
    private String currentVersion;
    private String contentVersion;
    private EvaluationContentSnapshot content;
    private ReviewerInboxStatus status;
    private boolean canEvaluate;
    private String evaluationUnavailableReason;
    private Integer correctionDeadlineDays;
    private EvaluationReleaseMode evaluationReleaseMode;
    private LocalDateTime plannedEvaluationReleaseDate;
    private List<EvaluationResponseDTO> evaluations;
}
