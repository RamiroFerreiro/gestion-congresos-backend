package com.tfi.gestion_congresos_backend.controllers;

import com.tfi.gestion_congresos_backend.dtos.evaluation.EvaluationRequestDTO;
import com.tfi.gestion_congresos_backend.dtos.evaluation.EvaluationResponseDTO;
import com.tfi.gestion_congresos_backend.dtos.user.MessageResponseDTO;
import com.tfi.gestion_congresos_backend.services.EvaluationService;
import com.tfi.gestion_congresos_backend.services.ReviewerEvaluationService;
import com.tfi.gestion_congresos_backend.dtos.evaluation.ReviewerEvaluationResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
@Tag(name = "Evaluations", description = "Operaciones relacionadas con la evaluación de trabajos (Papers)")
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final ReviewerEvaluationService reviewerEvaluationService;

    @GetMapping("/congress/{congressCode}/paper/{paperCode}/review")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consultar la pantalla de dictamen del evaluador asignado", description = "Devuelve el contenido a evaluar o su copia histórica y los intercambios anteriores. Conserva el anonimato de autores y evaluadores históricos y comprueba la asignación actual.")
    public ResponseEntity<ReviewerEvaluationResponseDTO> getReview(
            @PathVariable String congressCode, @PathVariable String paperCode) {
        return ResponseEntity.ok(reviewerEvaluationService.getReview(congressCode, paperCode));
    }

    ///----------------------------------------------------------GETS----------------------------------------------------------///
    @Operation(
            summary = "Obtener historial de evaluaciones de un trabajo",
            description = """
                    Obtiene la lista de evaluaciones asociadas a un Paper específico, ordenadas por fecha descendente.
                    Los autores ACCEPTED solo reciben evaluaciones liberadas. Los campos evaluatorCode y
                    evaluatorFullName se informan para administradores del congreso y superadministradores,
                    y para autores ACCEPTED únicamente en modalidad simple ciego. En modalidad doble ciego,
                    y para evaluadores asignados sin privilegios administrativos, ambos campos son null.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Evaluaciones obtenidas correctamente"
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/paper/{paperCode}")
    public ResponseEntity<List<EvaluationResponseDTO>> getEvaluationsByPaperCode(@PathVariable String paperCode) {
        return ResponseEntity.ok(evaluationService.getEvaluationsByPaperCode(paperCode));
    }

    ///----------------------------------------------------------POSTS----------------------------------------------------------///
    @Operation(
            summary = "Crear una evaluación",
            description = "Crea una evaluación y conserva el contenido evaluado. La devolución es opcional al aprobar y obligatoria con observaciones o al desaprobar. expectedVersion permite rechazar una pantalla desactualizada. Para NEEDS_REVISION correctionDays es opcional y positivo; si se omite se usan los días del congreso al liberar. newDeadline se calcula al publicar."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Evaluación creada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos enviados no son válidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró un Paper con el código especificado"
            )
    })
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/paper/{paperCode}")
    public ResponseEntity<EvaluationResponseDTO> createEvaluation(
            @PathVariable String paperCode,
            @Valid @RequestBody EvaluationRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(evaluationService.createEvaluation(paperCode, request));
    }

    @Operation(
            summary = "Liberar evaluaciones pendientes de un congreso (modo BATCH)",
            description = "Libera atómicamente las evaluaciones pendientes en modo BATCH. El vencimiento se calcula desde la liberación manual y se ajusta a un segundo antes del congreso. Si no queda tiempo para corregir, se rechaza el lote."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Evaluaciones liberadas correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El congreso está en modo IMMEDIATE, no hay nada que liberar manualmente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró un congreso con el código especificado"
            )
    })
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/congress/{congressCode}/release")
    public ResponseEntity<MessageResponseDTO> releasePendingEvaluations(@PathVariable String congressCode) {
        return ResponseEntity.ok(evaluationService.releasePendingEvaluations(congressCode));
    }

}
