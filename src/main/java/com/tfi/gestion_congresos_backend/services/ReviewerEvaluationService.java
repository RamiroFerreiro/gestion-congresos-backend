package com.tfi.gestion_congresos_backend.services;

import com.tfi.gestion_congresos_backend.dtos.evaluation.ReviewerEvaluationResponseDTO;

public interface ReviewerEvaluationService {
    ReviewerEvaluationResponseDTO getReview(String congressCode, String paperCode);
}
