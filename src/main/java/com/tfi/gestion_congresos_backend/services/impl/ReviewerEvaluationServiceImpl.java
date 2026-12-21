package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.dtos.evaluation.EvaluationResponseDTO;
import com.tfi.gestion_congresos_backend.dtos.evaluation.ReviewerEvaluationResponseDTO;
import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.entities.EvaluationContentSnapshot;
import com.tfi.gestion_congresos_backend.entities.Paper;
import com.tfi.gestion_congresos_backend.entities.User;
import com.tfi.gestion_congresos_backend.enums.PaperStatus;
import com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException;
import com.tfi.gestion_congresos_backend.repository.EvaluationRepository;
import com.tfi.gestion_congresos_backend.repository.PaperRepository;
import com.tfi.gestion_congresos_backend.security.SecurityEvaluator;
import com.tfi.gestion_congresos_backend.services.AuthorizationService;
import com.tfi.gestion_congresos_backend.services.EvaluationService;
import com.tfi.gestion_congresos_backend.services.ReviewerEvaluationService;
import com.tfi.gestion_congresos_backend.services.validation.CongressParticipantInstitutionValidator;
import com.tfi.gestion_congresos_backend.services.validation.PaperSummarySanitizer;
import com.tfi.gestion_congresos_backend.utils.ReviewerInboxStatusResolver;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewerEvaluationServiceImpl implements ReviewerEvaluationService {
    private final PaperRepository paperRepository;
    private final EvaluationRepository evaluationRepository;
    private final AuthorizationService authorizationService;
    private final SecurityEvaluator securityEvaluator;
    private final CongressParticipantInstitutionValidator institutionValidator;
    private final EvaluationService evaluationService;
    private final PaperSummarySanitizer summarySanitizer;

    @Override
    @Transactional(readOnly = true)
    public ReviewerEvaluationResponseDTO getReview(String congressCode, String paperCode) {
        User user = authorizationService.getAuthenticatedUserEntity();
        Paper paper = paperRepository.findByCode(paperCode)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el trabajo solicitado."));
        if (!paper.getCongress().getCode().equals(congressCode)
                || !securityEvaluator.isAssignedReviewer(user, paper)
                || paper.getStatus() == PaperStatus.NOT_SUBMITTED) {
            throw new AccessDeniedException("Solo podés consultar los trabajos que tenés asignados en este congreso.");
        }
        institutionValidator.validateAuthenticatedParticipantInstitution(congressCode);
        Congress congress = paper.getCongress();
        var evaluations = evaluationRepository.findByPaper_CodeOrderByEvaluationDateDesc(paperCode);
        var latest = evaluations.isEmpty() ? null : evaluations.get(0);
        boolean hasCurrentVerdict = evaluations.stream()
                .anyMatch(evaluation -> paper.getVersion().equals(evaluation.getEvaluatedVersion()));
        boolean pendingEvaluation = paper.getStatus() == PaperStatus.UNDER_EVALUATION && !hasCurrentVerdict;
        boolean canEvaluate = pendingEvaluation && congress.isEnabled()
                && !securityEvaluator.isParticipantOfPaper(paper.getPaperId(), user.getUserId());

        EvaluationContentSnapshot content = pendingEvaluation
                ? new EvaluationContentSnapshot(paper.getTitle(), paper.getThematicArea(),
                        summarySanitizer.sanitizeAndValidate(paper.getSummary()), new LinkedHashSet<>(paper.getKeywords()))
                : latest == null ? null : latest.getContentSnapshot();
        List<EvaluationResponseDTO> history = evaluationService.getEvaluationsByPaperCode(paperCode);
        return ReviewerEvaluationResponseDTO.builder()
                .paperCode(paper.getCode())
                .congressCode(congress.getCode())
                .congressName(congress.getName())
                .title(content == null ? paper.getTitle() : content.title())
                .thematicArea(content == null ? paper.getThematicArea() : content.thematicArea())
                .currentVersion(paper.getVersion())
                .contentVersion(pendingEvaluation || latest == null ? paper.getVersion() : latest.getEvaluatedVersion())
                .content(content)
                .status(ReviewerInboxStatusResolver.resolve(paper, latest))
                .canEvaluate(canEvaluate)
                .evaluationUnavailableReason(!congress.isEnabled() ? "El congreso está deshabilitado. Podés consultar la información, pero no emitir dictámenes."
                        : pendingEvaluation && !canEvaluate ? "Un autor del trabajo no puede evaluarlo." : null)
                .correctionDeadlineDays(congress.getCorrectionDeadlineDays())
                .evaluationReleaseMode(congress.getEvaluationReleaseMode())
                .plannedEvaluationReleaseDate(congress.getPlannedEvaluationReleaseDate())
                .evaluations(history)
                .build();
    }
}
